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
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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

			// 步骤 5-3-a: 批量更新主单和关联单状态为 CANCEL
			normalOrdersMapper.update(null,
					new LambdaUpdateWrapper<NormalOrders>()
							.in(NormalOrders::getOrderId, orderIds)
							.set(NormalOrders::getOrderStatus, "CANCEL"));
			orderAssociationsMapper.update(null,
					new LambdaUpdateWrapper<OrderAssociations>()
							.in(OrderAssociations::getOrderId, orderIds)
							.set(OrderAssociations::getOrderStatus, "CANCEL"));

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

			// 步骤 5-3-d: 逐单处理售后逻辑
			for (NormalOrders order : result) {
				long orderId = order.getOrderId();
				long companyId = order.getCompanyId();

				// 发票取消
				orderInvoiceCancelOnOrderCancelService.updateInvoiceStatusCancel(companyId, orderId, "cancel");

				// 供应商单取消
				long supplierCount = supplierOrderMapper.selectCount(
						new LambdaQueryWrapper<SupplierOrder>()
								.eq(SupplierOrder::getOrderId, orderId));
				if (supplierCount > 0) {
					supplierOrderMapper.update(null,
							new LambdaUpdateWrapper<SupplierOrder>()
									.eq(SupplierOrder::getOrderId, orderId)
									.set(SupplierOrder::getOrderStatus, "CANCEL"));
				}

				// 营销活动人数减一（Redis）
				Map<Long, Long> orderMarketingMap = marketingActivityMap.getOrDefault(order.getUserId(), Map.of());
				Long activityId = orderMarketingMap.get(orderId);
				if (activityId != null) {
					orderCancelMarketingJoinCountPort.lessJoinCount(companyId, order.getUserId(), activityId);
				}

				// 上分回退
				if (order.getUppointUse() != null && order.getUppointUse() > 0) {
					Map<String, Object> upointData = buildOrderDataMap(order);
					upointData.put("uppoint_use", order.getUppointUse());
					pointMemberMinusOrderUppointsService.minusOrderUppoints(upointData);
				}

				// 流程日志：经统一投递端口 fan-out 为异步 listener
				orderProcessLogPublishPort.publish(buildScheduleCancelNormalOrderProcessLogEntities(order));

				publishNormalOrderCancelMarketingDispatch(orderId, companyId);

				try {
					orderCancelResourceReleaseService.cancelRemainingAndRelease(order);
				} catch (RuntimeException e) {
					log.warn("[scheduleCancelOrders] release failed, cancel kept, orderId={}", orderId, e);
				}
			}

			// 步骤 5-3-f: 定向促销恢复（券由 releaseCoupon 处理）
			for (NormalOrders order : result) {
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

			// 4-A-1: 批量更新主单和关联单状态为 CANCEL
			normalOrdersMapper.update(null,
					new LambdaUpdateWrapper<NormalOrders>()
							.in(NormalOrders::getOrderId, orderIds)
							.set(NormalOrders::getOrderStatus, "CANCEL"));
			orderAssociationsMapper.update(null,
					new LambdaUpdateWrapper<OrderAssociations>()
							.in(OrderAssociations::getOrderId, orderIds)
							.set(OrderAssociations::getOrderStatus, "CANCEL"));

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

			// 4-A-3/4/5/6: 逐单处理售后逻辑
			for (NormalOrders order : result) {
				long orderId = order.getOrderId();
				long companyId = order.getCompanyId();

				// 4-A-4-a: 供应商单取消
				long supplierCount = supplierOrderMapper.selectCount(
						new LambdaQueryWrapper<SupplierOrder>()
								.eq(SupplierOrder::getOrderId, orderId));
				if (supplierCount > 0) {
					supplierOrderMapper.update(null,
							new LambdaUpdateWrapper<SupplierOrder>()
									.eq(SupplierOrder::getOrderId, orderId)
									.set(SupplierOrder::getOrderStatus, "CANCEL"));
				}

				// 4-A-4-c: 上分回退（仅 Redis）
				if (order.getUppointUse() != null && order.getUppointUse() > 0) {
					Map<String, Object> upointData = buildOrderDataMap(order);
					upointData.put("uppoint_use", order.getUppointUse());
					pointMemberMinusOrderUppointsService.minusOrderUppoints(upointData);
				}

				// 4-A-3: 营销活动人数减一（Redis）
				Map<Long, Long> orderMarketingMap = marketingActivityMap.getOrDefault(order.getUserId(), Map.of());
				Long activityId = orderMarketingMap.get(orderId);
				if (activityId != null) {
					orderCancelMarketingJoinCountPort.lessJoinCount(companyId, order.getUserId(), activityId);
				}

				// 4-A-5-a: 流程日志经统一投递端口 fan-out 为异步 listener
				orderProcessLogPublishPort.publish(buildScheduleCancelNormalOrderProcessLogEntities(order));

				publishNormalOrderCancelMarketingDispatch(orderId, companyId);

				try {
					orderCancelResourceReleaseService.cancelRemainingAndRelease(order);
				} catch (RuntimeException e) {
					log.warn("[scheduleOfflinePayCancelOrders] release failed, cancel kept, orderId={}", orderId, e);
				}
			}

			// 4-A-7: 定向促销恢复（券由 releaseCoupon 处理）
			for (NormalOrders order : result) {
				normalOrderCancelDiscountRestoreService.restoreOnAutoCancel(order);
			}

			// 4-A-8: 待处理线下转账 → 已取消（有 try-catch，失败不影响其他订单）
			for (NormalOrders order : result) {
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
		for (OrderPromotions promotion : promotions) {
			if (("marketing_activity".equals(promotion.getActivityType())
					|| "register_promotion".equals(promotion.getActivityType()))
					&& promotion.getUserId() != null
					&& promotion.getActivityId() != null) {
				orderCancelMarketingJoinCountPort.lessJoinCount(
						companyId, promotion.getUserId(), promotion.getActivityId());
			}
		}
		try {
			orderCancelResourceReleaseService.cancelRemainingAndRelease(order);
		} catch (RuntimeException e) {
			log.warn("[presaleTimeout] release failed, cancel kept, orderId={}", orderId, e);
		}
		normalOrderCancelDiscountRestoreService.restoreOnAutoCancel(order);
		publishNormalOrderCancelMarketingDispatch(orderId, companyId);
	}

	private static LambdaQueryWrapper<NormalOrders> canceledNormalRetryQuery() {
		LambdaQueryWrapper<NormalOrders> query =
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getOrderStatus, "CANCEL")
						.in(NormalOrders::getOrderClass, List.of("normal", "shopguide", "employee_purchase", "shopadmin"))
						.notIn(NormalOrders::getPayType, List.of("offline_pay", "point"));
		OrderCancelResourceReleaseService.boundCanceledLeftoverQuery(query);
		return query;
	}

	private static LambdaQueryWrapper<NormalOrders> canceledOfflinePayRetryQuery() {
		LambdaQueryWrapper<NormalOrders> query =
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getOrderStatus, "CANCEL")
						.eq(NormalOrders::getPayType, "offline_pay");
		OrderCancelResourceReleaseService.boundCanceledLeftoverQuery(query);
		return query;
	}

	private void retryCanceledLeftoverReleases(LambdaQueryWrapper<NormalOrders> countQuery) {
		long totalCount = normalOrdersMapper.selectCount(countQuery);
		if (totalCount <= 0L) {
			return;
		}
		int totalPage = (int) Math.ceil((double) totalCount / PAGE_SIZE);
		for (int i = 1; i <= totalPage; i++) {
			int offset = (i - 1) * PAGE_SIZE;
			LambdaQueryWrapper<NormalOrders> pageQuery =
					countQuery.clone().orderByAsc(NormalOrders::getOrderId).last("LIMIT " + offset + "," + PAGE_SIZE);
			List<NormalOrders> result = normalOrdersMapper.selectList(pageQuery);
			if (result == null || result.isEmpty()) {
				continue;
			}
			for (NormalOrders order : result) {
				try {
					orderCancelResourceReleaseService.retryReleaseFromCancelQty(order);
				} catch (RuntimeException e) {
					log.warn(
							"[scheduleCancelOrders] leftover retry failed, cancel kept, orderId={}",
							order.getOrderId(),
							e);
				}
			}
		}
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
