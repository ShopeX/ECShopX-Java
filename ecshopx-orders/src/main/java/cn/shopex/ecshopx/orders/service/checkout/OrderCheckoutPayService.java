package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingDefaults;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OrderCheckoutPayService {

	private static final ObjectMapper FALLBACK_JSON = new ObjectMapper();

	private final OrderCheckoutSnapshotService snapshotService;
	private final OrderCheckoutResourceService resourceService;
	private final OrderCheckoutReplaceService replaceService;
	private final OrdersPaymentDoPaymentService paymentService;
	private final OrderValiditySettingRedisReadService validitySettingReadService;
	private final TradeMapper tradeMapper;
	private final ObjectMapper objectMapper;
	private final OrderCheckoutTimeoutService checkoutTimeoutService;
	private final OrderCheckoutMaterializeService materializeService;

	public OrderCheckoutPayService(
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutResourceService resourceService,
			OrderCheckoutReplaceService replaceService,
			OrdersPaymentDoPaymentService paymentService,
			OrderValiditySettingRedisReadService validitySettingReadService,
			TradeMapper tradeMapper,
			ObjectMapper objectMapper,
			OrderCheckoutTimeoutService checkoutTimeoutService,
			OrderCheckoutMaterializeService materializeService) {
		this.snapshotService = snapshotService;
		this.resourceService = resourceService;
		this.replaceService = replaceService;
		this.paymentService = paymentService;
		this.validitySettingReadService = validitySettingReadService;
		this.tradeMapper = tradeMapper;
		this.objectMapper = objectMapper;
		this.checkoutTimeoutService = checkoutTimeoutService;
		this.materializeService = materializeService;
	}

	public Map<String, Object> payFrontCheckout(Map<String, Object> authInfo, Map<String, Object> payData) {
		long companyId = longVal(payData.get("company_id"));
		long userId = longVal(payData.get("user_id"));
		String payType = str(payData.get("pay_type"));
		int totalFee = intVal(payData.get("total_fee"), 0);
		int payFee = intVal(payData.get("pay_fee"), totalFee);
		String paramsJson = toJson(payData.get("checkout_params"));
		String orderDataJson = toJson(payData.get("checkout_order_data"));
		long expireAt = resolveExpireAt(companyId);
		String checkoutAction = str(payData.get("checkout_action"));

		if (OrderCheckoutReplaceService.CHECKOUT_ACTION_VIEW_OLD_ORDER.equals(checkoutAction)) {
			return viewOldOrderResponse(longVal(payData.get("old_order_id")));
		}

		boolean continueAfterPaidPopup =
				OrderCheckoutReplaceService.CHECKOUT_ACTION_CONTINUE_PAY.equals(checkoutAction);

		OrderCheckoutSnapshot snap;
		long snapshotIdBeforeRepay;
		boolean retryAfterPayFailure;
		int snapshotPayFee = payFee;
		if (continueAfterPaidPopup) {
			try {
				snap =
						replaceService.createPayingSnapshotForContinuePay(
								companyId,
								userId,
								OrderCheckoutSnapshotStatus.SCOPE_FRONT,
								payType,
								snapshotPayFee,
								expireAt,
								paramsJson,
								orderDataJson);
			} catch (ResourceException ex) {
				long materializedOrderId = longVal(payData.get("old_order_id"));
				if (materializedOrderId > 0L) {
					return continuePayBlockedResponse(materializedOrderId);
				}
				throw ex;
			}
			voidSupersededTimedOut(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT, snap.getSnapshotId());
			snapshotIdBeforeRepay = -1L;
			retryAfterPayFailure = false;
		} else {
			ResolveSnapshotResult resolved =
					resolveOrCreateSnapshot(
							companyId, userId, payType, snapshotPayFee, expireAt, paramsJson, orderDataJson);
			snap = resolved.snapshot();
			snapshotIdBeforeRepay = snap.getSnapshotId();
			retryAfterPayFailure = resolved.retryAfterPayFailure();

			Map<String, Object> currentPage =
					buildCurrentPage(payType, totalFee, snapshotPayFee, paramsJson, orderDataJson);
			boolean shouldRepay =
					retryAfterPayFailure
							|| (OrderCheckoutSnapshotStatus.PAYING.equals(snap.getStatus())
									&& StringUtils.hasText(snap.getTradeId()));
			if (shouldRepay) {
				OrderCheckoutReplaceService.ReplaceResult replaced =
						replaceService.repay(snap, currentPage);
				if (replaced.needPopup()) {
					return paidPopupResponse(replaced.oldOrderId());
				}
				snap = replaced.snapshot();
				if (snap.getSnapshotId() != snapshotIdBeforeRepay) {
					voidSupersededTimedOut(
							companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT, snap.getSnapshotId());
				}
			}
		}

		boolean newSnapshotFromReplace = snap.getSnapshotId() != snapshotIdBeforeRepay;
		boolean reuseExistingPayment =
				!retryAfterPayFailure
						&& OrderCheckoutSnapshotStatus.PAYING.equals(snap.getStatus())
						&& StringUtils.hasText(snap.getTradeId())
						&& !newSnapshotFromReplace;

		if (needsOccupyBeforePayment(
				continueAfterPaidPopup, retryAfterPayFailure, reuseExistingPayment, newSnapshotFromReplace)) {
			try {
				resourceService.occupy(snap);
			} catch (RuntimeException ex) {
				snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
				throw ex;
			}
		}

		Map<String, Object> paymentData = buildPaymentData(payData, snap, payFee);
		Map<String, Object> result;
		try {
			result = paymentService.doPayment(authInfo, paymentData, false);
		} catch (RuntimeException ex) {
			releaseOccupyAfterExplicitPayFail(snap);
			throw ex;
		}
		if (isExplicitSyncPayFailure(result)) {
			releaseOccupyAfterExplicitPayFail(snap);
		}
		bindTradeToSnapshot(snap, result);
		maybeMaterializeAfterLocalPaySuccess(result);
		return result;
	}

	private void maybeMaterializeAfterLocalPaySuccess(Map<String, Object> paymentResult) {
		if (paymentResult == null || !Boolean.TRUE.equals(paymentResult.get("pay_status"))) {
			return;
		}
		if (materializeService == null || tradeMapper == null) {
			return;
		}
		String tradeId = extractTradeId(paymentResult);
		if (!StringUtils.hasText(tradeId)) {
			return;
		}
		Trade trade = tradeMapper.selectById(tradeId);
		if (trade != null) {
			materializeService.onPaidTrade(trade);
		}
	}

	static boolean needsOccupyBeforePayment(
			boolean continueAfterPaidPopup,
			boolean retryAfterPayFailure,
			boolean reuseExistingPayment,
			boolean newSnapshotFromReplace) {
		if (newSnapshotFromReplace || continueAfterPaidPopup || reuseExistingPayment) {
			return false;
		}
		return true;
	}

	public static boolean isExplicitSyncPayFailure(Map<String, Object> paymentResult) {
		if (paymentResult == null) {
			return false;
		}
		String status = str(paymentResult.get("status")).toUpperCase(java.util.Locale.ROOT);
		if ("USERPAYING".equals(status)) {
			return false;
		}
		return OrderCheckoutTimeoutService.isExplicitChannelPayFailure(status);
	}

	private void releaseOccupyAfterExplicitPayFail(OrderCheckoutSnapshot snap) {
		if (checkoutTimeoutService == null || snap == null) {
			return;
		}
		checkoutTimeoutService.markPayFailedRetryable(snap);
	}

	private static Map<String, Object> paidPopupResponse(Long oldOrderId) {
		Map<String, Object> popup = new LinkedHashMap<>();
		popup.put("need_popup", true);
		popup.put("old_order_id", oldOrderId == null ? "" : String.valueOf(oldOrderId));
		popup.put("actions", OrderCheckoutReplaceService.paidPopupActions());
		return popup;
	}

	private static Map<String, Object> viewOldOrderResponse(long oldOrderId) {
		Map<String, Object> out = new LinkedHashMap<>();
		String id = String.valueOf(oldOrderId);
		out.put("order_id", id);
		out.put("old_order_id", id);
		return out;
	}

	private static Map<String, Object> continuePayBlockedResponse(long oldOrderId) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("old_order_id", String.valueOf(oldOrderId));
		out.put("checkout_continue_blocked", true);
		out.put("message", "上一笔已成交，当前修改因资源不足无法继续");
		return out;
	}

	private ResolveSnapshotResult resolveOrCreateSnapshot(
			long companyId,
			long userId,
			String payType,
			int totalFee,
			long expireAt,
			String paramsJson,
			String orderDataJson) {
		Optional<OrderCheckoutSnapshot> active =
				snapshotService.findActive(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		if (active.isPresent()
				&& OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE.equals(active.get().getStatus())) {
			OrderCheckoutSnapshot snap = active.get();
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAYING);
			snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
			return new ResolveSnapshotResult(snap, true);
		}
		OrderCheckoutSnapshot snap =
				snapshotService.createPayingSnapshot(
						companyId,
						userId,
						OrderCheckoutSnapshotStatus.SCOPE_FRONT,
						payType,
						totalFee,
						expireAt,
						paramsJson,
						orderDataJson);
		voidSupersededTimedOut(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT, snap.getSnapshotId());
		return new ResolveSnapshotResult(snap, false);
	}

	private void voidSupersededTimedOut(long companyId, long userId, String scope, long newSnapshotId) {
		snapshotService.voidTimedOutExcept(companyId, userId, scope, newSnapshotId);
	}

	private record ResolveSnapshotResult(OrderCheckoutSnapshot snapshot, boolean retryAfterPayFailure) {}

	private void bindTradeToSnapshot(OrderCheckoutSnapshot snap, Map<String, Object> paymentResult) {
		String tradeId = extractTradeId(paymentResult);
		if (!StringUtils.hasText(tradeId)) {
			return;
		}
		snapshotService.bindTradeId(snap.getSnapshotId(), tradeId);
		if (tradeMapper != null) {
			tradeMapper.update(
					null,
					new LambdaUpdateWrapper<Trade>()
							.eq(Trade::getTradeId, tradeId)
							.set(Trade::getSnapshotId, snap.getSnapshotId()));
		}
	}

	private static String extractTradeId(Map<String, Object> paymentResult) {
		if (paymentResult == null) {
			return "";
		}
		Object direct = paymentResult.get("trade_id");
		if (direct != null && StringUtils.hasText(String.valueOf(direct))) {
			return String.valueOf(direct).trim();
		}
		Object tradeInfo = paymentResult.get("trade_info");
		if (tradeInfo instanceof Map<?, ?> info) {
			Object nested = info.get("trade_id");
			if (nested != null && StringUtils.hasText(String.valueOf(nested))) {
				return String.valueOf(nested).trim();
			}
		}
		return "";
	}

	private Map<String, Object> buildPaymentData(
			Map<String, Object> payData, OrderCheckoutSnapshot snap, int payFee) {
		Map<String, Object> out = new LinkedHashMap<>(payData);
		String reservedOrderId = String.valueOf(snap.getReservedOrderId());
		out.put("order_id", reservedOrderId);
		out.put("order_id_numeric", snap.getReservedOrderId());
		out.put("checkout_snapshot_id", snap.getSnapshotId());
		out.put("pay_fee", payFee);
		out.remove("checkout_params");
		if (StringUtils.hasText(snap.getOrderDataJson())) {
			out.put("checkout_order_data", snap.getOrderDataJson());
			out.put("checkout_snapshot_order_data", snap.getOrderDataJson());
		} else {
			out.remove("checkout_order_data");
			out.remove("checkout_snapshot_order_data");
		}
		return out;
	}

	private long resolveExpireAt(long companyId) {
		if (validitySettingReadService == null) {
			return Instant.now().getEpochSecond() + 15 * 60L;
		}
		Map<String, Object> setting = validitySettingReadService.getOrderSetting(companyId);
		Object raw =
				setting != null
						? setting.get("order_cancel_time")
						: OrderValiditySettingDefaults.DEFAULTS.get("order_cancel_time");
		int minutes = intVal(raw, 15);
		if (minutes < 5) {
			minutes = 5;
		}
		return Instant.now().getEpochSecond() + minutes * 60L;
	}

	private Map<String, Object> buildCurrentPage(
			String payType, int totalFee, int payFee, String paramsJson, String orderDataJson) {
		Map<String, Object> page = new LinkedHashMap<>();
		page.put("pay_type", payType);
		page.put("total_fee", totalFee);
		page.put("pay_fee", payFee);
		Map<String, Object> checkoutParams = parseJsonObject(paramsJson);
		if (!checkoutParams.isEmpty()) {
			page.put("checkout_params", checkoutParams);
		}
		mergeJsonInto(page, paramsJson);
		mergeJsonInto(page, orderDataJson);
		return page;
	}

	private Map<String, Object> parseJsonObject(String raw) {
		if (raw == null || raw.isBlank()) {
			return new LinkedHashMap<>();
		}
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> parsed = mapper.readValue(raw, LinkedHashMap.class);
			return parsed != null ? parsed : new LinkedHashMap<>();
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	private void mergeJsonInto(Map<String, Object> target, String raw) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> parsed = mapper.readValue(raw, LinkedHashMap.class);
			if (parsed != null) {
				target.putAll(parsed);
			}
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	private String toJson(Object value) {
		if (value == null) {
			return "{}";
		}
		if (value instanceof String s) {
			return s.isBlank() ? "{}" : s;
		}
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			return mapper.writeValueAsString(value);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int intVal(Object o, int defaultValue) {
		if (o == null) {
			return defaultValue;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}
}