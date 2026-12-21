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
import cn.shopex.ecshopx.common.port.order.OrderCancelMarketingJoinCountPort;
import cn.shopex.ecshopx.common.dispatch.ConsumptionOrderJobDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.FinishOrderJobDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.NormalOrderCancelDispatchPublisher;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.orders.service.admin.NormalOrderCancelDiscountRestoreService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceCancelOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelUnpaidSideEffectService;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NormalOrderCronService {

	private static final int PAGE_SIZE = 20;

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderAssociationsMapper orderAssociationsMapper;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final SupplierOrderMapper supplierOrderMapper;
	private final OrderInvoiceCancelOnOrderCancelService orderInvoiceCancelOnOrderCancelService;
	private final PointMemberMinusOrderUppointsService pointMemberMinusOrderUppointsService;
	private final OrderCancelResourceReleaseService orderCancelResourceReleaseService;
	private final OrderCancelMarketingJoinCountPort orderCancelMarketingJoinCountPort;
	private final NormalOrderCancelDiscountRestoreService normalOrderCancelDiscountRestoreService;
	private final OfflinePaymentMarkCanceledOnOrderCancelService offlinePaymentMarkCanceledOnOrderCancelService;
	private final OrderProcessLogPublishPort orderProcessLogPublishPort;
	private final NormalOrderCancelDispatchPublisher normalOrderCancelDispatchPublisher;
	private final ConsumptionOrderJobDispatchPublisher consumptionOrderJobDispatchPublisher;
	private final FinishOrderJobDispatchPublisher finishOrderJobDispatchPublisher;

	@Value("${ecshopx.request-field.oem-shuyun:false}")
	private boolean oemShuyun;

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
	 * 售后期满消费累加：OEM（数云）场景下跳过；否则每 tick 向 slow 队列投递一次作业，由 worker
	 * 执行批处理。返回值 OEM 为 0；已发起投递为 1（与 {@link #scheduleFinishOrders()} 语义一致），不代表本
	 * tick 已标记订单数。
	 */
	public int scheduleConsumptionOrders() {
		if (oemShuyun) {
			log.info("[scheduleConsumptionOrders] oem-shuyun enabled, skip batch");
			return 0;
		}
		consumptionOrderJobDispatchPublisher.publish(Map.of("orderType", "normal", "pageSize", "100"));
		return 1;
	}

	/**
	 * 自动确认收货：每次调度将完成单批处理作业投递到异步队列，由 worker 执行等价于队列句柄的批处理逻辑。
	 *
	 * @return 每 tick 固定为 1，表示已发起一次投递；具体完成单数量在 worker 侧统计
	 */
	public int scheduleFinishOrders() {
		finishOrderJobDispatchPublisher.publish(Collections.emptyMap());
		return 1;
	}

	/**
	 * 自动取消超时未支付的普通订单。
	 * 每分钟执行，先统计总页数再逐页批量取消+处理售后逻辑。
	 * @return 本次共取消的订单数
	 */
	public int scheduleCancelOrders() {
		log.info("[scheduleCancelOrders] 自动取消订单");

		orderCancelResourceReleaseService.beginLeftoverCronRun();
		try {
			return scheduleCancelOrdersInRun();
		} finally {
			orderCancelResourceReleaseService.endLeftoverCronRun();
		}
	}

	private int scheduleCancelOrdersInRun() {
		long nowEpoch = System.currentTimeMillis() / 1000L;
		long autoCancelThreshold = nowEpoch + 60;

		long totalCount = normalOrdersMapper.selectCount(autoCancelUnpaidQuery(autoCancelThreshold));

		int cancelledCount = 0;
		if (totalCount == 0) {
			retryCanceledLeftoverReleases(canceledNormalRetryQuery());
			orderCancelResourceReleaseService.retryPayedPartialCancelLeftovers();
			return 0;
		}

		int totalPage = (int) Math.ceil((double) totalCount / PAGE_SIZE);

		for (int i = 1; i <= totalPage; i++) {
			List<NormalOrders> result = normalOrdersMapper.selectList(
					autoCancelUnpaidQuery(autoCancelThreshold).last("LIMIT " + PAGE_SIZE));

			List<Long> orderIds = result.stream()
					.map(NormalOrders::getOrderId)
					.collect(Collectors.toList());

			if (orderIds.isEmpty()) {
				continue;
			}

			// 步骤 5-3-c: 查询促销关联，按 activity_type 分类
			List<OrderPromotions> promotions = orderPromotionsMapper.selectList(
					new LambdaQueryWrapper<OrderPromotions>()
							.in(OrderPromotions::getMoid, orderIds));

			// marketingActivityMap: userId -> (orderId -> activityId)
			Map<Long, Map<Long, Long>> marketingActivityMap = new HashMap<>();

			for (OrderPromotions p : promotions) {
				if ("marketing_activity".equals(p.getActivityType())
						|| "register_promotion".equals(p.getActivityType())) {
					if (p.getUserId() != null && p.getMoid() != null && p.getActivityId() != null) {
						marketingActivityMap
								.computeIfAbsent(p.getUserId(), k -> new HashMap<>())
								.put(p.getMoid(), p.getActivityId());
					}
				}
			}

			// 步骤 5-3-a/d: 逐单事务写入取消状态与 cancel_item_num，并释放资源
			for (NormalOrders order : result) {
				runPerOrderCancelTransaction(
						() -> cancelOneUnpaidOrder(order, marketingActivityMap, true));
				normalOrderCancelDiscountRestoreService.restoreOnAutoCancel(order);
			}

			cancelledCount += result.size();
		}

		retryCanceledLeftoverReleases(canceledNormalRetryQuery());
		orderCancelResourceReleaseService.retryPayedPartialCancelLeftovers();
		return cancelledCount;
	}

	/**
	 * 超时未支付关单候选：普通单 + 预售定金/全款未付（{@code pay_status=NOTPAY}）。
	 * 已付定金的预售（{@code ADVANCE_PAY}/{@code TAIL_PAY}）仍由尾款超时处理，避免通用关单误杀且不退款。
	 */
	private static LambdaQueryWrapper<NormalOrders> autoCancelUnpaidQuery(long autoCancelThreshold) {
		return new LambdaQueryWrapper<NormalOrders>()
				.apply("CAST(auto_cancel_time AS UNSIGNED) < {0}", autoCancelThreshold)
				.gt(NormalOrders::getAutoCancelTime, "0")
				.eq(NormalOrders::getOrderStatus, "NOTPAY")
				.in(NormalOrders::getOrderClass, List.of("normal", "shopguide", "employee_purchase"))
				.notIn(NormalOrders::getPayType, List.of("offline_pay", "point"))
				.and(w -> w.isNull(NormalOrders::getIsPresale)
						.or()
						.eq(NormalOrders::getIsPresale, false)
						.or(p -> p.eq(NormalOrders::getIsPresale, true)
								.eq(NormalOrders::getPayStatus, "NOTPAY")));
	}

	/**
	 * 自动取消超时未支付的线下转账订单（pay_type=offline_pay）。
	 * 仅处理 check_status IS NULL 或 check_status != 0 的订单，排除待审核状态。
	 * @return 本次共取消的订单数
	 */
	public int scheduleOfflinePayCancelOrders() {
		log.info("[scheduleOfflinePayCancelOrders] 自动取消线下支付超时未支付订单");

		orderCancelResourceReleaseService.beginLeftoverCronRun();
		try {
			return scheduleOfflinePayCancelOrdersInRun();
		} finally {
			orderCancelResourceReleaseService.endLeftoverCronRun();
		}
	}

	private int scheduleOfflinePayCancelOrdersInRun() {
		long autoCancelThreshold = System.currentTimeMillis() / 1000L + 60;

		long totalCount = normalOrdersMapper.countOfflinePayCancelable(autoCancelThreshold);

		int cancelledCount = 0;
		if (totalCount == 0) {
			retryCanceledLeftoverReleases(canceledOfflinePayRetryQuery());
			return 0;
		}

		int totalPage = (int) Math.ceil((double) totalCount / PAGE_SIZE);

		for (int i = 1; i <= totalPage; i++) {
			List<NormalOrders> result = normalOrdersMapper.selectOfflinePayCancelable(autoCancelThreshold, PAGE_SIZE);

			List<Long> orderIds = result.stream()
					.map(NormalOrders::getOrderId)
					.collect(Collectors.toList());

			if (orderIds.isEmpty()) {
				continue;
			}

			List<OrderPromotions> promotions = orderPromotionsMapper.selectList(
					new LambdaQueryWrapper<OrderPromotions>()
							.in(OrderPromotions::getMoid, orderIds));

			Map<Long, Map<Long, Long>> marketingActivityMap = new HashMap<>();

			for (OrderPromotions p : promotions) {
				if ("marketing_activity".equals(p.getActivityType())
						|| "register_promotion".equals(p.getActivityType())) {
					if (p.getUserId() != null && p.getMoid() != null && p.getActivityId() != null) {
						marketingActivityMap
								.computeIfAbsent(p.getUserId(), k -> new HashMap<>())
								.put(p.getMoid(), p.getActivityId());
					}
				}
			}

			// 4-A-1/3/4/5/6: 逐单事务写入取消状态与 cancel_item_num，并释放资源
			for (NormalOrders order : result) {
				runPerOrderCancelTransaction(
						() -> cancelOneUnpaidOrder(order, marketingActivityMap, false));
				normalOrderCancelDiscountRestoreService.restoreOnAutoCancel(order);
				try {
					offlinePaymentMarkCanceledOnOrderCancelService.markCanceledIfPending(
							order.getCompanyId(), order.getOrderId());
				} catch (Exception e) {
					log.debug("[scheduleOfflinePayCancelOrders] markOfflinePaymentCanceled failed, orderId={}",
							order.getOrderId(), e);
				}
			}

			cancelledCount += result.size();
		}

		retryCanceledLeftoverReleases(canceledOfflinePayRetryQuery());
		return cancelledCount;
	}

	/**
	 * Reuses normal auto-cancel side effects for presale tail timeout.
	 * Presale inventory, node refunds, and order-level point reversal stay in presale flow.
	 */
	public void applyPresaleTimeoutCancelSideEffects(NormalOrders order) {
		long orderId = order.getOrderId();
		long companyId = order.getCompanyId();
		orderInvoiceCancelOnOrderCancelService.updateInvoiceStatusCancel(companyId, orderId, "cancel");
		supplierOrderMapper.update(
				null,
				new LambdaUpdateWrapper<SupplierOrder>()
						.eq(SupplierOrder::getCompanyId, companyId)
						.eq(SupplierOrder::getOrderId, orderId)
						.set(SupplierOrder::getOrderStatus, "CANCEL"));
		List<OrderPromotions> promotions = orderPromotionsMapper.selectList(
				new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, orderId));
		java.util.ArrayList<Long> activityIds = new java.util.ArrayList<>();
		for (OrderPromotions promotion : promotions) {
			if (("marketing_activity".equals(promotion.getActivityType())
					|| "register_promotion".equals(promotion.getActivityType()))
					&& promotion.getUserId() != null
					&& promotion.getActivityId() != null) {
				activityIds.add(promotion.getActivityId());
			}
		}
		scheduleUnpaidJoinCount(order, activityIds);
		try {
			orderCancelResourceReleaseService.cancelRemainingAndRelease(committedCanceledOrder(order));
		} catch (RuntimeException e) {
			log.warn("[presaleTimeout] release failed, cancel kept, orderId={}", orderId, e);
		}
		normalOrderCancelDiscountRestoreService.restoreOnAutoCancel(order);
		publishNormalOrderCancelMarketingDispatch(orderId, companyId);
	}

	private void cancelOneUnpaidOrder(
			NormalOrders order,
			Map<Long, Map<Long, Long>> marketingActivityMap,
			boolean cancelInvoice) {
		long orderId = order.getOrderId();
		long companyId = order.getCompanyId();
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getOrderId, orderId)
						.set(NormalOrders::getOrderStatus, "CANCEL")
						.set(NormalOrders::getCancelResourcePending, 1));
		orderAssociationsMapper.update(
				null,
				new LambdaUpdateWrapper<OrderAssociations>()
						.eq(OrderAssociations::getOrderId, orderId)
						.set(OrderAssociations::getOrderStatus, "CANCEL"));

		if (cancelInvoice) {
			orderInvoiceCancelOnOrderCancelService.updateInvoiceStatusCancel(companyId, orderId, "cancel");
		}

		long supplierCount =
				supplierOrderMapper.selectCount(
						new LambdaQueryWrapper<SupplierOrder>().eq(SupplierOrder::getOrderId, orderId));
		if (supplierCount > 0) {
			supplierOrderMapper.update(
					null,
					new LambdaUpdateWrapper<SupplierOrder>()
							.eq(SupplierOrder::getOrderId, orderId)
							.set(SupplierOrder::getOrderStatus, "CANCEL"));
		}

		Map<Long, Long> orderMarketingMap =
				marketingActivityMap.getOrDefault(order.getUserId(), Map.of());
		Long activityId = orderMarketingMap.get(orderId);
		scheduleUnpaidSideEffects(order, activityId == null ? List.of() : List.of(activityId));

		orderProcessLogPublishPort.publish(buildScheduleCancelNormalOrderProcessLogEntities(order));
		publishNormalOrderCancelMarketingDispatch(orderId, companyId);

		try {
			orderCancelResourceReleaseService.cancelRemainingAndRelease(committedCanceledOrder(order));
		} catch (RuntimeException e) {
			log.warn(
					"[{}] release failed, cancel kept, orderId={}",
					cancelInvoice ? "scheduleCancelOrders" : "scheduleOfflinePayCancelOrders",
					orderId,
					e);
		}
	}

	private void scheduleUnpaidSideEffects(NormalOrders order, List<Long> activityIds) {
		if (unpaidSideEffectService != null) {
			unpaidSideEffectService.schedule(order, activityIds);
			return;
		}
		Runnable action =
				() -> {
					applyJoinCountNow(order, activityIds);
					if (order.getUppointUse() != null && order.getUppointUse() > 0) {
						Map<String, Object> upointData = buildOrderDataMap(order);
						upointData.put("uppoint_use", order.getUppointUse());
						pointMemberMinusOrderUppointsService.minusOrderUppoints(upointData);
					}
				};
		runAfterCancelCommit(action);
	}

	private void scheduleUnpaidJoinCount(NormalOrders order, List<Long> activityIds) {
		if (unpaidSideEffectService != null) {
			unpaidSideEffectService.scheduleJoinCount(order, activityIds);
			return;
		}
		runAfterCancelCommit(() -> applyJoinCountNow(order, activityIds));
	}

	private void applyJoinCountNow(NormalOrders order, List<Long> activityIds) {
		if (activityIds == null) {
			return;
		}
		for (Long id : activityIds) {
			if (id != null && order.getUserId() != null) {
				orderCancelMarketingJoinCountPort.lessJoinCount(
						order.getCompanyId(), order.getUserId(), id);
			}
		}
	}

	private void runAfterCancelCommit(Runnable action) {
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

	private NormalOrders committedCanceledOrder(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return order;
		}
		NormalOrders persisted =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, order.getCompanyId())
								.eq(NormalOrders::getOrderId, order.getOrderId())
								.last("LIMIT 1"));
		if (persisted != null && "CANCEL".equalsIgnoreCase(persisted.getOrderStatus())) {
			return persisted;
		}
		order.setOrderStatus("CANCEL");
		order.setCancelResourcePending(1);
		return order;
	}

	private static LambdaQueryWrapper<NormalOrders> canceledNormalRetryQuery() {
		return OrderCancelResourceReleaseService.canceledLeftoverRetryQuery()
				.in(NormalOrders::getOrderClass, List.of("normal", "shopguide", "employee_purchase", "shopadmin"))
				.notIn(NormalOrders::getPayType, List.of("offline_pay"));
	}

	private static LambdaQueryWrapper<NormalOrders> canceledOfflinePayRetryQuery() {
		return OrderCancelResourceReleaseService.canceledLeftoverRetryQuery()
				.eq(NormalOrders::getPayType, "offline_pay");
	}

	private void retryCanceledLeftoverReleases(LambdaQueryWrapper<NormalOrders> countQuery) {
		orderCancelResourceReleaseService.retryCanceledLeftoverReleases(countQuery);
	}

	private Map<String, Object> buildScheduleCancelNormalOrderProcessLogEntities(NormalOrders order) {
		LinkedHashMap<String, Object> m = new LinkedHashMap<>();
		m.put("order_id", order.getOrderId());
		m.put("company_id", order.getCompanyId());
		m.put("operator_type", "system");
		m.put("operator_id", 0L);
		m.put("remarks", "订单取消");
		m.put("detail", "订单单号：" + order.getOrderId() + "，取消订单退款");
		m.put("supplier_id", 0L);
		m.put("is_show", true);
		return m;
	}

	private void publishNormalOrderCancelMarketingDispatch(long orderId, long companyId) {
		Map<String, Object> payload = new HashMap<>();
		payload.put("order_id", orderId);
		payload.put("company_id", companyId);
		payload.put("source", "normal_order_cron_schedule_cancel");
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					normalOrderCancelDispatchPublisher.publish(payload);
				}
			});
		} else {
			normalOrderCancelDispatchPublisher.publish(payload);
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
