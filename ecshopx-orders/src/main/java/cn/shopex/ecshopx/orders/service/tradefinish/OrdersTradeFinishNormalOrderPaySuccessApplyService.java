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
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutMaterializeService;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceService;
import cn.shopex.ecshopx.orders.service.resource.OrderPaidAssetConfirmService;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.audit.OrderAuditPaySuccessWriter;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleSnapshotSupport;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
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
	private final OrderPaidAssetConfirmService orderPaidAssetConfirmService;
	private OrderFulfillResourceService orderFulfillResourceService;
	private TradeMapper tradeMapper;
	private OrderCheckoutMaterializeService orderCheckoutMaterializeService;
	private OrderAuditPaySuccessWriter orderAuditPaySuccessWriter;

	public OrdersTradeFinishNormalOrderPaySuccessApplyService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderAssociationsMapper orderAssociationsMapper,
			SupplierOrderMapper supplierOrderMapper,
			OrderValiditySettingRedisReadService orderValiditySettingRedisReadService,
			OrderPresalePaymentStateService presalePaymentStateService,
			ThirdPartyTradeUpdateDispatchPublisher thirdPartyTradeUpdateDispatchPublisher,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort) {
		this(
				normalOrdersMapper,
				normalOrdersItemsMapper,
				orderAssociationsMapper,
				supplierOrderMapper,
				orderValiditySettingRedisReadService,
				presalePaymentStateService,
				thirdPartyTradeUpdateDispatchPublisher,
				new OrderPaidAssetConfirmService(
						orderCouponResourcePort, orderPointResourcePort, orderQuotaResourcePort));
	}

	@Autowired
	public OrdersTradeFinishNormalOrderPaySuccessApplyService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderAssociationsMapper orderAssociationsMapper,
			SupplierOrderMapper supplierOrderMapper,
			OrderValiditySettingRedisReadService orderValiditySettingRedisReadService,
			OrderPresalePaymentStateService presalePaymentStateService,
			ThirdPartyTradeUpdateDispatchPublisher thirdPartyTradeUpdateDispatchPublisher,
			OrderPaidAssetConfirmService orderPaidAssetConfirmService) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderAssociationsMapper = orderAssociationsMapper;
		this.supplierOrderMapper = supplierOrderMapper;
		this.orderValiditySettingRedisReadService = orderValiditySettingRedisReadService;
		this.presalePaymentStateService = presalePaymentStateService;
		this.thirdPartyTradeUpdateDispatchPublisher = thirdPartyTradeUpdateDispatchPublisher;
		this.orderPaidAssetConfirmService = orderPaidAssetConfirmService;
	}

	@Autowired
	public void setOrderFulfillResourceService(OrderFulfillResourceService orderFulfillResourceService) {
		this.orderFulfillResourceService = orderFulfillResourceService;
	}

	@Autowired
	public void setTradeMapper(TradeMapper tradeMapper) {
		this.tradeMapper = tradeMapper;
	}

	@Autowired
	public void setOrderCheckoutMaterializeService(
			OrderCheckoutMaterializeService orderCheckoutMaterializeService) {
		this.orderCheckoutMaterializeService = orderCheckoutMaterializeService;
	}

	@Autowired
	public void setOrderAuditPaySuccessWriter(OrderAuditPaySuccessWriter orderAuditPaySuccessWriter) {
		this.orderAuditPaySuccessWriter = orderAuditPaySuccessWriter;
	}

	private void applyAuditWhenFulfillable(long companyId, long orderId) {
		if (orderAuditPaySuccessWriter != null) {
			orderAuditPaySuccessWriter.applyWhenFulfillable(companyId, orderId);
		}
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
	 *
	 * <p>{@link Isolation#READ_COMMITTED} is required because checkout materialize commits the formal
	 * order in a nested {@code REQUIRES_NEW} transaction. Under MySQL REPEATABLE READ the first trade
	 * lookup would hide that newly committed row and leave the order {@code NOTPAY}.
	 */
	@Transactional(
			propagation = Propagation.REQUIRES_NEW,
			isolation = Isolation.READ_COMMITTED,
			rollbackFor = Exception.class)
	public Optional<Map<String, Object>> markPayedIfNeeded(Map<String, Object> tradeFinishPayload) {
		if (tradeFinishPayload == null || tradeFinishPayload.isEmpty()) {
			return Optional.empty();
		}
		if (!"SUCCESS".equals(trim(tradeFinishPayload.get("trade_state")))) {
			return Optional.empty();
		}
		maybeMaterializeCheckoutSnapshot(tradeFinishPayload);
		Long companyId = longFrom(tradeFinishPayload.get("company_id"));
		Long orderId = longFrom(tradeFinishPayload.get("order_id"));
		if (companyId == null || companyId <= 0L || orderId == null || orderId <= 0L) {
			return Optional.empty();
		}
		String tradeSource = normalizeSourceType(tradeFinishPayload.get("trade_source_type"));
		if (tradeSource.isEmpty()
				|| (!NORMAL_TRADE_SOURCE_TYPES.contains(tradeSource)
						&& !isCheckoutOrderPayTrade(tradeSource, tradeFinishPayload))) {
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
			NormalOrders reloaded =
					normalOrdersMapper.selectOne(
							new LambdaQueryWrapper<NormalOrders>()
									.eq(NormalOrders::getCompanyId, companyId)
									.eq(NormalOrders::getOrderId, orderId)
									.last("LIMIT 1"));
			if (isFullyPaidOrder(reloaded)) {
				scheduleConfirmPaidOrderAssetsAfterCommit(
						companyId, orderId, reloaded, tradeFinishPayload, true);
			}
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
							.set(SupplierOrder::getPayStatus, "PAYED")
							.set(SupplierOrder::getUpdateTime, (int) (System.currentTimeMillis() / 1000L)));
		}

		existing.setOrderStatus(targetOrderStatus);
		existing.setPayStatus("PAYED");
		maybeAutoCompleteShopadminOrShopscreenZiti(companyId, orderId, existing);
		applyAuditWhenFulfillable(companyId, orderId);
		scheduleSaasErpTradeUpdateAfterCommit(companyId, orderId, existing);
		scheduleConfirmPaidOrderAssetsAfterCommit(
				companyId, orderId, existing, tradeFinishPayload, false);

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
		if ("CANCEL".equals(trim(order.getOrderStatus())) || "CLOSED".equals(payStatus)) {
			return Optional.empty();
		}
		if ("PAYED".equals(payStatus) || "DONE".equals(trim(order.getOrderStatus()))) {
			scheduleConfirmPaidOrderAssetsAfterCommit(
					companyId, orderId, order, tradeFinishPayload, true);
			return Optional.empty();
		}
		String nodeType = trim(tradeFinishPayload.get("presale_node_type"));
		String tradeId = trim(tradeFinishPayload.get("trade_id"));
		if (!nodeType.isEmpty()) {
			if (!applyMarkedPresaleTrade(companyId, orderId, payStatus, nodeType, tradeId, tradeFinishPayload)) {
				return Optional.empty();
			}
		} else if (!applyLegacyPresaleTrade(companyId, orderId, payStatus, presaleTypeOf(order),
				tradeId.isEmpty() ? null : tradeId, tradeFinishPayload)) {
			return Optional.empty();
		}

		NormalOrders after =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		return syncPresaleOrderPaySuccess(tradeFinishPayload, companyId, orderId, tradeSource, after);
	}

	boolean isBoundPresaleTrade(long companyId, long orderId, String tradeId) {
		return presalePaymentStateService.isBoundPaidTrade(companyId, orderId, tradeId);
	}

	private boolean applyMarkedPresaleTrade(long companyId, long orderId, String payStatus, String nodeType,
			String tradeId, Map<String, Object> payload) {
		if (tradeId.isEmpty() || "PAYED".equals(payStatus)
				|| !("deposit".equals(nodeType) || "full".equals(nodeType) || "tail".equals(nodeType))) {
			return false;
		}
		// cur_pay_fee is the original amount before conversion to the channel currency.
		int fee = intVal(payload.getOrDefault("cur_pay_fee", payload.get("pay_fee")));
		if ("point".equals(trim(payload.get("pay_type")))) {
			fee = 0; // point trade amounts are in points, not cents
		}
		if (fee != presalePaymentStateService.cashPayableOf(companyId, orderId, nodeType)) {
			return false;
		}
		switch (nodeType) {
			case "deposit" -> presalePaymentStateService.completeDeposit(companyId, orderId, tradeId);
			case "full" -> presalePaymentStateService.completeFull(companyId, orderId, tradeId);
			case "tail" -> {
				if (tradeId.equals(presalePaymentStateService.depositChannelTradeId(companyId, orderId))) {
					return false;
				}
				presalePaymentStateService.completeTailAfterChannelSuccess(companyId, orderId, tradeId);
				presalePaymentStateService.syncOrderPayedIfTailAlreadyPaid(companyId, orderId);
			}
			default -> throw new IllegalStateException("Unknown presale node: " + nodeType);
		}
		return true;
	}

	private boolean applyLegacyPresaleTrade(long companyId, long orderId, String payStatus, String presaleType,
			String tradeId, Map<String, Object> tradeFinishPayload) {
		switch (payStatus) {
			case "NOTPAY" -> {
				if ("full".equals(presaleType)) {
					presalePaymentStateService.completeFull(companyId, orderId, tradeId);
				} else {
					presalePaymentStateService.completeDeposit(companyId, orderId, tradeId);
				}
			}
			case "ADVANCE_PAY", "TAIL_PAY" -> {
				// 仅无标记的历史交易使用旧的金额/单号判断。
				if (!shouldApplyTailTradeFinish(companyId, orderId, payStatus, presaleType, tradeFinishPayload)) {
					return false;
				}
				presalePaymentStateService.completeTailAfterChannelSuccess(companyId, orderId, tradeId);
				presalePaymentStateService.syncOrderPayedIfTailAlreadyPaid(companyId, orderId);
			}
			default -> {
				return presalePaymentStateService.syncOrderPayedIfTailAlreadyPaid(companyId, orderId);
			}
		}
		return true;
	}

	private Optional<Map<String, Object>> syncPresaleOrderPaySuccess(Map<String, Object> tradeFinishPayload,
			long companyId, long orderId, String tradeSource, NormalOrders after) {
		if (after == null) {
			return Optional.empty();
		}
		if ("ADVANCE_PAY".equals(trim(after.getPayStatus()))) {
			supplierOrderMapper.update(
					null,
					new LambdaUpdateWrapper<SupplierOrder>()
							.eq(SupplierOrder::getCompanyId, companyId)
							.eq(SupplierOrder::getOrderId, orderId)
							.eq(SupplierOrder::getOrderStatus, "NOTPAY")
							.in(SupplierOrder::getPayStatus, "NOTPAY", "ADVANCE_PAY", "TAIL_PAY")
							.set(SupplierOrder::getPayStatus, "ADVANCE_PAY")
							.set(SupplierOrder::getUpdateTime, (int) (System.currentTimeMillis() / 1000L)));
			return Optional.empty();
		}
		if (!"PAYED".equals(trim(after.getPayStatus()))) {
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
							.set(SupplierOrder::getPayStatus, "PAYED")
							.set(SupplierOrder::getUpdateTime, (int) (System.currentTimeMillis() / 1000L)));
		}

		after.setOrderStatus(targetOrderStatus);
		after.setPayStatus("PAYED");
		maybeAutoCompleteShopadminOrShopscreenZiti(companyId, orderId, after);
		applyAuditWhenFulfillable(companyId, orderId);
		scheduleConfirmPaidOrderAssetsAfterCommit(
				companyId, orderId, after, tradeFinishPayload, true);

		return Optional.of(buildPaySuccessPayload(tradeFinishPayload, companyId, orderId));
	}

	private static String presaleTypeOf(NormalOrders order) {
		if ("full".equals(OrderPresaleSnapshotSupport.presaleType(order.getPresaleSnapshot()))) {
			return "full";
		}
		return "deposit";
	}

	/**
	 * TradeFinish 尾款推进：现金金额须对齐尾款应付，渠道单须与定金渠道单区分。
	 * {@code ADVANCE_PAY} 定金/尾款现金等额时，须有定金渠道单供核对。
	 */
	boolean shouldApplyTailTradeFinish(
			long companyId,
			long orderId,
			String payStatus,
			String presaleType,
			Map<String, Object> tradeFinishPayload) {
		if ("full".equals(presaleType)
				|| !("ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus))) {
			return false;
		}
		int payFee = intVal(tradeFinishPayload.get("pay_fee"));
		int depositCash = presalePaymentStateService.cashPayableOf(companyId, orderId, "deposit");
		int tailCash = presalePaymentStateService.cashPayableOf(companyId, orderId, "tail");
		String tradeId = trim(tradeFinishPayload.get("trade_id"));
		if (payFee <= 0 || payFee != tailCash || tradeId.isEmpty()) {
			return false;
		}
		String depositTradeId = trim(presalePaymentStateService.depositChannelTradeId(companyId, orderId));
		if (tradeId.equals(depositTradeId)) {
			return false;
		}
		return "TAIL_PAY".equals(payStatus) || payFee != depositCash || !depositTradeId.isEmpty();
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
		Set<Long> itemIds = new HashSet<>();
		for (NormalOrdersItems item : items) {
			if (item == null || item.getId() == null) {
				continue;
			}
			itemIds.add(item.getId());
		}
		orderFulfillResourceService.fulfillRemaining(companyId, orderId, itemIds);
		for (Long itemId : itemIds) {
			normalOrdersItemsMapper.update(
					null,
					new LambdaUpdateWrapper<NormalOrdersItems>()
							.eq(NormalOrdersItems::getId, itemId)
							.set(NormalOrdersItems::getDeliveryStatus, "DONE")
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

	/**
	 * 已支付提交后再经 {@link OrderPaidAssetConfirmService} 的 REQUIRES_NEW 事务确认资产。
	 * 无真实事务时立即确认，便于单测断言。
	 */
	private void scheduleConfirmPaidOrderAssetsAfterCommit(
			long companyId,
			long orderId,
			NormalOrders order,
			Map<String, Object> tradeFinishPayload,
			boolean pendingOnly) {
		Runnable confirm =
				() -> confirmPaidOrderAssetsIfNeeded(
						companyId, orderId, order, tradeFinishPayload, pendingOnly);
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							confirm.run();
						}
					});
			return;
		}
		confirm.run();
	}

	/**
	 * 全额支付成功后确认券/积分/限购。零元创单与店务落库已在 Task 6 确认；线下收款由
	 * {@code OfflinePaymentDoCheckService} 确认。已支付重试仅在资源仍待确认时再次确认。
	 * 确认失败向上抛出，订单保持已支付。
	 */
	private void confirmPaidOrderAssetsIfNeeded(
			long companyId,
			long orderId,
			NormalOrders order,
			Map<String, Object> tradeFinishPayload,
			boolean pendingOnly) {
		if (order == null) {
			return;
		}
		if (pendingOnly && !isFullyPaidOrder(order)) {
			return;
		}
		if ("offline_pay".equals(trim(tradeFinishPayload.get("pay_type")))) {
			return;
		}
		if ("shopadmin".equals(trim(order.getOrderClass()))) {
			return;
		}
		if (isZeroFee(order.getTotalFee())) {
			return;
		}
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		int point = order.getPointUse() == null ? 0 : Math.max(0, order.getPointUse());
		orderPaidAssetConfirmService.confirmUnconfirmedPaidOrderAssets(companyId, userId, orderId, point);
	}

	private static boolean isFullyPaidOrder(NormalOrders order) {
		if (order == null) {
			return false;
		}
		String orderStatus = trim(order.getOrderStatus());
		String payStatus = trim(order.getPayStatus());
		return "PAYED".equals(payStatus)
				|| "PAYED".equals(orderStatus)
				|| "DONE".equals(orderStatus)
				|| "WAIT_GROUPS_SUCCESS".equals(orderStatus);
	}

	private static boolean isZeroFee(String totalFee) {
		if (totalFee == null || totalFee.isBlank()) {
			return false;
		}
		try {
			return new BigDecimal(totalFee.trim()).compareTo(BigDecimal.ZERO) == 0;
		} catch (NumberFormatException e) {
			return false;
		}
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

	private static boolean isCheckoutOrderPayTrade(String tradeSource, Map<String, Object> tradeFinishPayload) {
		Long snapshotId = longFrom(tradeFinishPayload.get("snapshot_id"));
		return "order_pay".equals(tradeSource) && snapshotId != null && snapshotId > 0L;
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

	private void maybeMaterializeCheckoutSnapshot(Map<String, Object> tradeFinishPayload) {
		if (orderCheckoutMaterializeService == null || tradeMapper == null) {
			return;
		}
		String tradeId = trim(tradeFinishPayload.get("trade_id"));
		if (tradeId.isEmpty()) {
			return;
		}
		Trade trade = tradeMapper.selectById(tradeId);
		if (trade == null || trade.getSnapshotId() == null || trade.getSnapshotId() <= 0L) {
			return;
		}
		orderCheckoutMaterializeService.onPaidTrade(trade);
	}
}
