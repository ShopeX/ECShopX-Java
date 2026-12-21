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
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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

			// 3-4-A: 批量更新主单状态为 CANCEL
			normalOrdersMapper.update(null,
					new LambdaUpdateWrapper<NormalOrders>()
							.in(NormalOrders::getOrderId, orderIds)
							.set(NormalOrders::getOrderStatus, "CANCEL"));

			// 3-4-B: 批量更新关联单状态为 CANCEL
			orderAssociationsMapper.update(null,
					new LambdaUpdateWrapper<OrderAssociations>()
							.in(OrderAssociations::getOrderId, orderIds)
							.set(OrderAssociations::getOrderStatus, "CANCEL"));

			// 3-4-D: 逐 order 处理资源释放与流程日志
			for (NormalOrders order : result) {
				try {
					orderCancelResourceReleaseService.cancelRemainingAndRelease(order);
				} catch (RuntimeException e) {
					log.warn("[groupsScheduleCancel] release failed, cancel kept, orderId={}", order.getOrderId(), e);
				}

				// D-2: 回退上分（条件：uppoint_use > 0，仅写 Redis）
				if (order.getUppointUse() != null && order.getUppointUse() > 0) {
					Map<String, Object> upointData = buildOrderDataMap(order);
					upointData.put("uppoint_use", order.getUppointUse());
					pointMemberMinusOrderUppointsService.minusOrderUppoints(upointData);
				}

				// D-3: 发布流程日志（经统一派发总线，由 OrderProcessLogDispatchListener 落库）
				orderProcessLogPublishPort.publish(
						GroupsNormalScheduleCancelOrderProcessLogEntities.buildForScheduleCancel(order));
			}

			cancelledCount += result.size();
		}

		retryCanceledLeftoverReleases();
		return cancelledCount;
	}

	private void retryCanceledLeftoverReleases() {
		LambdaQueryWrapper<NormalOrders> query =
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getOrderStatus, "CANCEL")
						.eq(NormalOrders::getOrderClass, "groups");
		OrderCancelResourceReleaseService.boundCanceledLeftoverQuery(query);
		long totalCount = normalOrdersMapper.selectCount(query);
		if (totalCount <= 0L) {
			return;
		}
		int totalPage = (int) Math.ceil((double) totalCount / PAGE_SIZE);
		for (int i = 1; i <= totalPage; i++) {
			int offset = (i - 1) * PAGE_SIZE;
			List<NormalOrders> result =
					normalOrdersMapper.selectList(
							query.clone()
									.orderByAsc(NormalOrders::getOrderId)
									.last("LIMIT " + offset + "," + PAGE_SIZE));
			if (result == null || result.isEmpty()) {
				continue;
			}
			for (NormalOrders order : result) {
				try {
					orderCancelResourceReleaseService.retryReleaseFromCancelQty(order);
				} catch (RuntimeException e) {
					log.warn(
							"[groupsScheduleCancel] leftover retry failed, cancel kept, orderId={}",
							order.getOrderId(),
							e);
				}
			}
		}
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
