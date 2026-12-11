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

package cn.shopex.ecshopx.orders.service.tradefinish;

import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class OrdersTradeFinishNormalOrderPaySuccessApplyService {

	private static final Logger log =
			LoggerFactory.getLogger(OrdersTradeFinishNormalOrderPaySuccessApplyService.class);

	private static final Set<String> NORMAL_TRADE_SOURCE_TYPES = Set.of(
			"normal",
			"normal_normal",
			"normal_groups",
			"normal_seckill",
			"normal_community",
			"bargain",
			"normal_shopguide",
			"normal_pointsmall",
			"normal_employee_purchase");

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderAssociationsMapper orderAssociationsMapper;
	private final SupplierOrderMapper supplierOrderMapper;
	private final OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	private final OrderPresalePaymentStateService presalePaymentStateService;
	private final ThirdPartyTradeUpdateDispatchPublisher thirdPartyTradeUpdateDispatchPublisher;

	public OrdersTradeFinishNormalOrderPaySuccessApplyService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderAssociationsMapper orderAssociationsMapper,
			SupplierOrderMapper supplierOrderMapper,
			OrderValiditySettingRedisReadService orderValiditySettingRedisReadService,
			OrderPresalePaymentStateService presalePaymentStateService,
			ThirdPartyTradeUpdateDispatchPublisher thirdPartyTradeUpdateDispatchPublisher) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderAssociationsMapper = orderAssociationsMapper;
		this.supplierOrderMapper = supplierOrderMapper;
		this.orderValiditySettingRedisReadService = orderValiditySettingRedisReadService;
		this.presalePaymentStateService = presalePaymentStateService;
		this.thirdPartyTradeUpdateDispatchPublisher = thirdPartyTradeUpdateDispatchPublisher;
	}

	/**
	 * When trade finish indicates a successful mall normal-order payment, transitions {@code NOTPAY} or
	 * {@code PART_PAYMENT} rows to the trade-success status and returns the async follow-up payload; otherwise
	 * empty.
	 *
	 * <p>{@link Propagation#REQUIRES_NEW} is required because TradeFinish often runs inside an outer payment
	 * TX {@code afterCommit}: joining that already-committed TX and registering another {@code afterCommit}
	 * never fires (Spring snapshots synchronizations before invoking them). A fresh TX commits PAYED, then
	 * its own afterCommit publishes {@code TradeUpdate}.
	 */
	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public Optional<Map<String, Object>> markPayedIfNeeded(Map<String, Object> tradeFinishPayload) {
		if (tradeFinishPayload == null || tradeFinishPayload.isEmpty()) {
			return Optional.empty();
		}
		if (!"SUCCESS".equals(trim(tradeFinishPayload.get("trade_state")))) {
			return Optional.empty();
		}
		Long companyId = longFrom(tradeFinishPayload.get("company_id"));
		Long orderId = longFrom(tradeFinishPayload.get("order_id"));
		if (companyId == null || companyId <= 0L || orderId == null || orderId <= 0L) {
			return Optional.empty();
		}
		String tradeSource = normalizeSourceType(tradeFinishPayload.get("trade_source_type"));
		if (tradeSource.isEmpty() || !NORMAL_TRADE_SOURCE_TYPES.contains(tradeSource)) {
			return Optional.empty();
		}

		NormalOrders existing =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (existing == null) {
			return Optional.empty();
		}

		if (Boolean.TRUE.equals(existing.getIsPresale())) {
			return markPresaleTradeFinishIfNeeded(tradeFinishPayload, companyId, orderId, existing, tradeSource);
		}

		String targetOrderStatus = "normal_groups".equals(tradeSource) ? "WAIT_GROUPS_SUCCESS" : "PAYED";
		// PHP：店务收银自提支付后 DONE；云仓立即购买（uses_platform_item_stock）保持 PAYED 待发货
		if (!"WAIT_GROUPS_SUCCESS".equals(targetOrderStatus)
				&& "shopadmin".equals(trim(existing.getOrderClass()))
				&& !usesPlatformItemStock(existing)) {
			targetOrderStatus = "DONE";
		}

		int updatedNormal =
				normalOrdersMapper.update(
						null,
						new LambdaUpdateWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.in(NormalOrders::getOrderStatus, "NOTPAY", "PART_PAYMENT")
								.set(NormalOrders::getOrderStatus, targetOrderStatus)
								.set(NormalOrders::getPayStatus, "PAYED"));
		if (updatedNormal <= 0) {
			return Optional.empty();
		}

		orderAssociationsMapper.update(
				null,
				new LambdaUpdateWrapper<OrderAssociations>()
						.eq(OrderAssociations::getCompanyId, companyId)
						.eq(OrderAssociations::getOrderId, orderId)
						.in(OrderAssociations::getOrderStatus, "NOTPAY", "PART_PAYMENT")
						.set(OrderAssociations::getOrderStatus, targetOrderStatus));

		if ("PAYED".equals(targetOrderStatus) || "DONE".equals(targetOrderStatus)) {
			supplierOrderMapper.update(
					null,
					new LambdaUpdateWrapper<SupplierOrder>()
							.eq(SupplierOrder::getCompanyId, companyId)
							.eq(SupplierOrder::getOrderId, orderId)
							.in(SupplierOrder::getOrderStatus, "NOTPAY", "PART_PAYMENT")
							.set(SupplierOrder::getOrderStatus, targetOrderStatus)
							.set(SupplierOrder::getPayStatus, "PAYED"));
		}

		existing.setOrderStatus(targetOrderStatus);
		existing.setPayStatus("PAYED");
		maybeAutoCompleteShopadminOrShopscreenZiti(companyId, orderId, existing);
		scheduleSaasErpTradeUpdateAfterCommit(companyId, orderId, existing);

		return Optional.of(buildPaySuccessPayload(tradeFinishPayload, companyId, orderId));
	}

	/**
	 * 预售单：走节点状态机（定金 → {@code ADVANCE_PAY}，尾款/全款 → {@code PAYED}），
	 * 禁止按普通单在定金阶段就把 {@code order_status}/{@code pay_status} 置为 {@code PAYED}。
	 */
	private Optional<Map<String, Object>> markPresaleTradeFinishIfNeeded(
			Map<String, Object> tradeFinishPayload,
			long companyId,
			long orderId,
			NormalOrders order,
			String tradeSource) {
		String payStatus = trim(order.getPayStatus());
		String presaleType = presaleTypeOf(order);
		String tradeId = trim(tradeFinishPayload.get("trade_id"));
		if (tradeId.isEmpty()) {
			tradeId = null;
		}
		switch (payStatus) {
			case "NOTPAY" -> {
				if ("full".equals(presaleType)) {
					presalePaymentStateService.completeFull(companyId, orderId, tradeId);
				} else {
					presalePaymentStateService.completeDeposit(companyId, orderId, tradeId);
				}
			}
			case "ADVANCE_PAY", "TAIL_PAY" -> {
				// 定金渠道成功常先回调 completeDeposit 再 TradeFinish；ADVANCE_PAY 须用 pay_fee 区分尾款 trade
				if (!shouldApplyTailTradeFinish(companyId, orderId, payStatus, presaleType, tradeFinishPayload)) {
					return Optional.empty();
				}
				presalePaymentStateService.completeTailAfterChannelSuccess(companyId, orderId, tradeId);
				presalePaymentStateService.syncOrderPayedIfTailAlreadyPaid(companyId, orderId);
			}
			default -> {
				if (!presalePaymentStateService.syncOrderPayedIfTailAlreadyPaid(companyId, orderId)) {
					return Optional.empty();
				}
			}
		}

		NormalOrders after =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (after == null || !"PAYED".equals(trim(after.getPayStatus()))) {
			return Optional.empty();
		}

		String targetOrderStatus = "normal_groups".equals(tradeSource) ? "WAIT_GROUPS_SUCCESS" : "PAYED";
		if (!"WAIT_GROUPS_SUCCESS".equals(targetOrderStatus)
				&& "shopadmin".equals(trim(after.getOrderClass()))
				&& !usesPlatformItemStock(after)) {
			targetOrderStatus = "DONE";
		}

		orderAssociationsMapper.update(
				null,
				new LambdaUpdateWrapper<OrderAssociations>()
						.eq(OrderAssociations::getCompanyId, companyId)
						.eq(OrderAssociations::getOrderId, orderId)
						.eq(OrderAssociations::getOrderStatus, "NOTPAY")
						.set(OrderAssociations::getOrderStatus, targetOrderStatus));

		if ("PAYED".equals(targetOrderStatus) || "DONE".equals(targetOrderStatus)) {
			supplierOrderMapper.update(
					null,
					new LambdaUpdateWrapper<SupplierOrder>()
							.eq(SupplierOrder::getCompanyId, companyId)
							.eq(SupplierOrder::getOrderId, orderId)
							.in(SupplierOrder::getOrderStatus, "NOTPAY", "PART_PAYMENT")
							.set(SupplierOrder::getOrderStatus, targetOrderStatus)
							.set(SupplierOrder::getPayStatus, "PAYED"));
		}

		after.setOrderStatus(targetOrderStatus);
		after.setPayStatus("PAYED");
		maybeAutoCompleteShopadminOrShopscreenZiti(companyId, orderId, after);

		return Optional.of(buildPaySuccessPayload(tradeFinishPayload, companyId, orderId));
	}

	private static String presaleTypeOf(NormalOrders order) {
		if (order.getPresaleSnapshot() != null && order.getPresaleSnapshot().contains("\"presale_type\":\"full\"")) {
			return "full";
		}
		return "deposit";
	}

	/**
	 * TradeFinish 尾款推进：{@code TAIL_PAY} 固定；{@code ADVANCE_PAY} 须本笔 {@code pay_fee} 对齐尾款现金应付。
	 * 定金/尾款现金等额时再用本笔 {@code trade_id} 与定金节点渠道单区分，避免重复对账误完结。
	 */
	boolean shouldApplyTailTradeFinish(
			long companyId,
			long orderId,
			String payStatus,
			String presaleType,
			Map<String, Object> tradeFinishPayload) {
		if ("full".equals(presaleType)) {
			return false;
		}
		if ("TAIL_PAY".equals(payStatus)) {
			return true;
		}
		if (!"ADVANCE_PAY".equals(payStatus)) {
			return false;
		}
		int payFee = intVal(tradeFinishPayload.get("pay_fee"));
		int depositCash = presalePaymentStateService.cashPayableOf(companyId, orderId, "deposit");
		int tailCash = presalePaymentStateService.cashPayableOf(companyId, orderId, "tail");
		if (payFee <= 0 || payFee != tailCash) {
			return false;
		}
		if (payFee == depositCash) {
			String tradeId = trim(tradeFinishPayload.get("trade_id"));
			String depositTradeId = presalePaymentStateService.depositChannelTradeId(companyId, orderId);
			if (tradeId.isEmpty() || depositTradeId == null || depositTradeId.isEmpty()) {
				return false;
			}
			return !tradeId.equals(depositTradeId);
		}
		return true;
	}

	/**
	 * PHP {@code AbstractNormalOrder::orderStatusUpdate} fires {@code TradeUpdateEvent} whenever the new status is
	 * not {@code PART_PAYMENT}. This path only leaves {@code NOTPAY} or {@code PART_PAYMENT}, so the SaasErp add
	 * is always scheduled.
	 *
	 * <p>Defer only while a real TX is still open ({@link
	 * TransactionSynchronizationManager#isActualTransactionActive()}). With {@code REQUIRES_NEW} on {@link
	 * #markPayedIfNeeded}, that is this method's own TX — its afterCommit will fire. If somehow called with
	 * synchronizations but no actual TX (zombie afterCommit without a new TX), publish immediately.
	 */
	private void scheduleSaasErpTradeUpdateAfterCommit(long companyId, long orderId, NormalOrders order) {
		Map<String, Object> erp = new LinkedHashMap<>();
		erp.put("company_id", companyId);
		erp.put("order_id", orderId);
		if (order.getUserId() != null) {
			erp.put("user_id", order.getUserId());
		}
		String orderClass = trim(order.getOrderClass());
		erp.put("order_class", orderClass.isEmpty() ? "normal" : orderClass);
		Runnable publish =
				() -> {
					log.info(
							"SaasErp TradeUpdate publish companyId={} orderId={} orderClass={}",
							companyId,
							orderId,
							erp.get("order_class"));
					thirdPartyTradeUpdateDispatchPublisher.publish(erp);
				};
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			log.info(
					"SaasErp TradeUpdate defer afterCommit companyId={} orderId={} orderClass={}",
					companyId,
					orderId,
					erp.get("order_class"));
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							publish.run();
						}
					});
			return;
		}
		log.info(
				"SaasErp TradeUpdate publish immediate companyId={} orderId={} orderClass={} (no active TX)",
				companyId,
				orderId,
				erp.get("order_class"));
		publish.run();
	}

	/** 店务代客 / 大屏自提单支付成功后自动完成自提与收货。 */
	private void maybeAutoCompleteShopadminOrShopscreenZiti(
			long companyId, long orderId, NormalOrders order) {
		boolean isShopscreen = Boolean.TRUE.equals(order.getIsShopscreen());
		boolean isShopadmin = "shopadmin".equals(trim(order.getOrderClass()));
		if (!isShopscreen && !isShopadmin) {
			return;
		}
		if (!"PAYED".equals(trim(order.getPayStatus()))) {
			return;
		}
		if (!"ziti".equals(trim(order.getReceiptType()))) {
			return;
		}

		boolean isLogistics = Boolean.TRUE.equals(order.getIsLogistics());
		int nowSec = (int) (System.currentTimeMillis() / 1000L);
		int aftersalesDays = intVal(orderValiditySettingRedisReadService.readPlatformSetting(companyId)
				.get("latest_aftersale_time"));
		int autoCloseAftersalesTime = nowSec + aftersalesDays * 86400;

		boolean partialDelivery = markNonLogisticsItemsDelivered(companyId, orderId, autoCloseAftersalesTime);

		LambdaUpdateWrapper<NormalOrders> uw = new LambdaUpdateWrapper<>();
		uw.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getOrderId, orderId)
				.set(NormalOrders::getZitiStatus, "DONE")
				.set(NormalOrders::getUpdateTime, nowSec);
		if (!isLogistics) {
			int leftAftersalesNum = sumItemNums(companyId, orderId);
			uw.set(NormalOrders::getOrderStatus, "DONE")
					.set(NormalOrders::getDeliveryStatus, "DONE")
					.set(NormalOrders::getDeliveryTime, nowSec)
					.set(NormalOrders::getEndTime, (long) nowSec)
					.set(NormalOrders::getOrderAutoCloseAftersalesTime, autoCloseAftersalesTime)
					.set(NormalOrders::getLeftAftersalesNum, leftAftersalesNum);
		} else if (partialDelivery) {
			uw.set(NormalOrders::getDeliveryStatus, "PARTAIL");
		}
		normalOrdersMapper.update(null, uw);
	}

	private boolean markNonLogisticsItemsDelivered(long companyId, long orderId, int autoCloseAftersalesTime) {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.eq(NormalOrdersItems::getOrderId, orderId)
								.and(w -> w.eq(NormalOrdersItems::getIsLogistics, false)
										.or()
										.isNull(NormalOrdersItems::getIsLogistics)));
		if (items == null || items.isEmpty()) {
			return false;
		}
		for (NormalOrdersItems item : items) {
			if (item == null || item.getId() == null) {
				continue;
			}
			int num = item.getNum() == null ? 0 : item.getNum();
			normalOrdersItemsMapper.update(
					null,
					new LambdaUpdateWrapper<NormalOrdersItems>()
							.eq(NormalOrdersItems::getId, item.getId())
							.set(NormalOrdersItems::getDeliveryStatus, "DONE")
							.set(NormalOrdersItems::getDeliveryItemNum, num)
							.set(NormalOrdersItems::getAutoCloseAftersalesTime, autoCloseAftersalesTime));
		}
		return true;
	}

	private int sumItemNums(long companyId, long orderId) {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.eq(NormalOrdersItems::getOrderId, orderId));
		int sum = 0;
		if (items == null) {
			return 0;
		}
		for (NormalOrdersItems item : items) {
			if (item == null || item.getNum() == null) {
				continue;
			}
			sum += item.getNum();
		}
		return sum;
	}

	private static Map<String, Object> buildPaySuccessPayload(
			Map<String, Object> tradeFinishPayload, long companyId, long orderId) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("company_id", companyId);
		out.put("order_id", orderId);
		copyIfPresent(tradeFinishPayload, out, "user_id");
		copyIfPresent(tradeFinishPayload, out, "pay_type");
		copyIfPresent(tradeFinishPayload, out, "trade_source_type");
		copyIfPresent(tradeFinishPayload, out, "distributor_id");
		copyIfPresent(tradeFinishPayload, out, "merchant_id");
		copyIfPresent(tradeFinishPayload, out, "transaction_id");
		copyIfPresent(tradeFinishPayload, out, "trade_id");
		copyIfPresent(tradeFinishPayload, out, "total_fee");
		copyIfPresent(tradeFinishPayload, out, "pay_fee");
		copyIfPresent(tradeFinishPayload, out, "discount_fee");
		return out;
	}

	private static void copyIfPresent(Map<String, Object> from, Map<String, Object> to, String key) {
		if (from.containsKey(key)) {
			to.put(key, from.get(key));
		}
	}

	private static boolean usesPlatformItemStock(NormalOrders order) {
		Integer v = order.getUsesPlatformItemStock();
		return v != null && v != 0;
	}

	private static String normalizeSourceType(Object raw) {
		String s = trim(raw);
		return s.isEmpty() ? "" : s.toLowerCase(Locale.ROOT);
	}

	private static String trim(Object raw) {
		return raw == null ? "" : String.valueOf(raw).trim();
	}

	private static int intVal(Object raw) {
		if (raw == null) {
			return 0;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static Long longFrom(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
