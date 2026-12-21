/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.service;

import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.orderlog.GroupsNormalScheduleCancelOrderProcessLogEntities;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelUnpaidSideEffectService;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupsOrderService {

	private static final int PAGE_SIZE = 20;

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderAssociationsMapper orderAssociationsMapper;
	private final OrderCancelResourceReleaseService orderCancelResourceReleaseService;
	private final PointMemberMinusOrderUppointsService pointMemberMinusOrderUppointsService;
	private final OrderProcessLogPublishPort orderProcessLogPublishPort;

	private PlatformTransactionManager transactionManager;
	private OrderCancelUnpaidSideEffectService unpaidSideEffectService;

	@Autowired(required = false)
	void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	@Autowired(required = false)
	void setUnpaidSideEffectService(OrderCancelUnpaidSideEffectService unpaidSideEffectService) {
		this.unpaidSideEffectService = unpaidSideEffectService;
	}

	/**
	 * 自动取消超时未支付的拼团订单（order_class = 'groups'）。
	 * 每分钟执行，先统计满足条件的总数再逐页批量取消，同步恢复商品库存、拼团活动库存、积分，并发布流程日志事件。
	 *
	 * @return 本次共取消的订单数
	 */
	public int scheduleCancelOrders() {
		orderCancelResourceReleaseService.beginLeftoverCronRun();
		try {
			return scheduleCancelOrdersInRun();
		} finally {
			orderCancelResourceReleaseService.endLeftoverCronRun();
		}
	}

	private int scheduleCancelOrdersInRun() {
		long threshold = System.currentTimeMillis() / 1000L + 60;

		long totalCount = normalOrdersMapper.selectCount(
				new LambdaQueryWrapper<NormalOrders>()
						.apply("CAST(auto_cancel_time AS UNSIGNED) < {0}", threshold)
						.eq(NormalOrders::getOrderStatus, "NOTPAY")
						.eq(NormalOrders::getOrderClass, "groups"));

		int cancelledCount = 0;
		if (totalCount == 0) {
			retryCanceledLeftoverReleases();
			return 0;
		}

		int totalPage = (int) Math.ceil((double) totalCount / PAGE_SIZE);

		for (int i = 1; i <= totalPage; i++) {
			List<NormalOrders> result = normalOrdersMapper.selectList(
					new LambdaQueryWrapper<NormalOrders>()
							.apply("CAST(auto_cancel_time AS UNSIGNED) < {0}", threshold)
							.eq(NormalOrders::getOrderStatus, "NOTPAY")
							.eq(NormalOrders::getOrderClass, "groups")
							.last("LIMIT " + PAGE_SIZE));

			List<Long> orderIds = result.stream()
					.map(NormalOrders::getOrderId)
					.collect(Collectors.toList());

			if (orderIds.isEmpty()) {
				continue;
			}

			// 3-4-A/B/D: 逐单事务写入取消状态与 cancel_item_num，并释放资源
			for (NormalOrders order : result) {
				runPerOrderCancelTransaction(() -> cancelOneUnpaidOrder(order));
			}

			cancelledCount += result.size();
		}

		retryCanceledLeftoverReleases();
		return cancelledCount;
	}

	private void cancelOneUnpaidOrder(NormalOrders order) {
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getOrderId, order.getOrderId())
						.set(NormalOrders::getOrderStatus, "CANCEL")
						.set(NormalOrders::getCancelResourcePending, 1));
		orderAssociationsMapper.update(
				null,
				new LambdaUpdateWrapper<OrderAssociations>()
						.eq(OrderAssociations::getOrderId, order.getOrderId())
						.set(OrderAssociations::getOrderStatus, "CANCEL"));
		order.setOrderStatus("CANCEL");
		order.setCancelResourcePending(1);
		try {
			orderCancelResourceReleaseService.cancelRemainingAndRelease(order);
		} catch (RuntimeException e) {
			log.warn("[groupsScheduleCancel] release failed, cancel kept, orderId={}", order.getOrderId(), e);
		}

		scheduleUnpaidSideEffects(order);

		orderProcessLogPublishPort.publish(
				GroupsNormalScheduleCancelOrderProcessLogEntities.buildForScheduleCancel(order));
	}

	private void scheduleUnpaidSideEffects(NormalOrders order) {
		if (unpaidSideEffectService != null) {
			unpaidSideEffectService.schedule(order, List.of());
			return;
		}
		if (order.getUppointUse() == null || order.getUppointUse() <= 0) {
			return;
		}
		Runnable action =
				() -> {
					Map<String, Object> upointData = buildOrderDataMap(order);
					upointData.put("uppoint_use", order.getUppointUse());
					pointMemberMinusOrderUppointsService.minusOrderUppoints(upointData);
				};
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							action.run();
						}
					});
			return;
		}
		action.run();
	}

	private void runPerOrderCancelTransaction(Runnable action) {
		if (transactionManager == null) {
			action.run();
			return;
		}
		new TransactionTemplate(transactionManager).executeWithoutResult(status -> action.run());
	}

	private void retryCanceledLeftoverReleases() {
		orderCancelResourceReleaseService.retryCanceledLeftoverReleases(
				OrderCancelResourceReleaseService.canceledLeftoverRetryQuery()
						.eq(NormalOrders::getOrderClass, "groups"));
	}

	private Map<String, Object> buildOrderDataMap(NormalOrders order) {
		Map<String, Object> data = new HashMap<>();
		data.put("order_id", order.getOrderId());
		data.put("company_id", order.getCompanyId());
		data.put("user_id", order.getUserId());
		data.put("point_use", order.getPointUse() != null ? order.getPointUse() : 0);
		data.put("uppoint_use", order.getUppointUse() != null ? order.getUppointUse() : 0);
		data.put("pay_type", order.getPayType() != null ? order.getPayType() : "");
		return data;
	}
}
