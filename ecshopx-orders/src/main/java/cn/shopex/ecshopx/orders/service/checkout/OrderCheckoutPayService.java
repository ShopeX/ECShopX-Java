package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.dispatch.NormalOrderPaySuccessDispatchPublisher;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishReconcileService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OrderCheckoutPayService {

	private static final String CHECKOUT_STALE_MESSAGE = "结算已失效，请重新提交结算";
	private static final ObjectMapper FALLBACK_JSON = new ObjectMapper();
	private static final ObjectMapper SNAKE_ROW =
			new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

	private final OrderCheckoutSnapshotService snapshotService;
	private final OrdersPaymentDoPaymentService paymentService;
	private final TradeMapper tradeMapper;
	private final OrderCheckoutTimeoutService checkoutTimeoutService;
	private final OrderCheckoutMaterializeService materializeService;
	private final OrdersTradeFinishReconcileService reconcileService;
	private final NormalOrderPaySuccessDispatchPublisher paySuccessPublisher;

	public OrderCheckoutPayService(
			OrderCheckoutSnapshotService snapshotService,
			OrdersPaymentDoPaymentService paymentService,
			TradeMapper tradeMapper,
			OrderCheckoutTimeoutService checkoutTimeoutService,
			OrderCheckoutMaterializeService materializeService,
			OrdersTradeFinishReconcileService reconcileService,
			NormalOrderPaySuccessDispatchPublisher paySuccessPublisher) {
		this.snapshotService = snapshotService;
		this.paymentService = paymentService;
		this.tradeMapper = tradeMapper;
		this.checkoutTimeoutService = checkoutTimeoutService;
		this.materializeService = materializeService;
		this.reconcileService = reconcileService;
		this.paySuccessPublisher = paySuccessPublisher;
	}

	public static boolean isFrontCheckoutPay(Map<String, Object> data) {
		if (data == null) {
			return false;
		}
		Object created = data.get("order_created");
		if (created == null) {
			return false;
		}
		if (created instanceof Boolean b) {
			return !b;
		}
		String raw = String.valueOf(created).trim();
		return "false".equalsIgnoreCase(raw) || "0".equals(raw);
	}

	public Map<String, Object> payFrontCheckout(Map<String, Object> authInfo, Map<String, Object> payData) {
		if (!isFrontCheckoutPay(payData)) {
			throw new ResourceException(CHECKOUT_STALE_MESSAGE);
		}
		long companyId = longVal(payData.get("company_id"));
		long userId = longVal(payData.get("user_id"));
		long reservedOrderId = resolveReservedOrderId(payData);
		if (reservedOrderId <= 0L) {
			throw new BadRequestException("缺少订单号");
		}

		OrderCheckoutSnapshot snap =
				snapshotService
						.findFrontByReservedOrderId(companyId, userId, reservedOrderId)
						.orElseThrow(() -> new ResourceException(CHECKOUT_STALE_MESSAGE));
		if (!OrderCheckoutSnapshotStatus.PAYING.equals(snap.getStatus())) {
			throw new ResourceException(CHECKOUT_STALE_MESSAGE);
		}

		int payFee = resolvePayFee(payData, snap);
		Map<String, Object> paymentData = buildPaymentData(payData, snap, payFee);

		Map<String, Object> result;
		try {
			result = paymentService.doPayment(authInfo, paymentData, false);
		} catch (RuntimeException ex) {
			releaseOccupyAfterExplicitPayFail(snap, ex);
			throw ex;
		}
		if (isExplicitSyncPayFailure(result)) {
			releaseOccupyAfterExplicitPayFail(snap, null);
		}
		bindTradeToSnapshot(snap, result);
		maybeMaterializeAfterLocalPaySuccess(result);
		return result;
	}

	private static long resolveReservedOrderId(Map<String, Object> payData) {
		long fromNumeric = longVal(payData.get("order_id_numeric"));
		if (fromNumeric > 0L) {
			return fromNumeric;
		}
		return longVal(payData.get("order_id"));
	}

	private static int resolvePayFee(Map<String, Object> payData, OrderCheckoutSnapshot snap) {
		int totalFee = intVal(payData.get("total_fee"), 0);
		int payFee = intVal(payData.get("pay_fee"), 0);
		if (payFee > 0) {
			return payFee;
		}
		if (totalFee > 0) {
			return totalFee;
		}
		Integer snapFee = snap.getTotalFee();
		return snapFee != null && snapFee > 0 ? snapFee : 0;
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
			reconcileLocalPaySuccess(trade);
		}
	}

	private void reconcileLocalPaySuccess(Trade trade) {
		if (reconcileService == null || trade == null) {
			return;
		}
		Map<String, Object> payload;
		try {
			payload = SNAKE_ROW.convertValue(trade, new TypeReference<Map<String, Object>>() {});
		} catch (IllegalArgumentException ex) {
			return;
		}
		Optional<Map<String, Object>> paySuccess = reconcileService.reconcile(payload);
		if (paySuccessPublisher != null) {
			paySuccess.ifPresent(paySuccessPublisher::publish);
		}
	}

	public static boolean isExplicitSyncPayFailure(Map<String, Object> paymentResult) {
		if (paymentResult == null) {
			return false;
		}
		String status = str(paymentResult.get("status")).toUpperCase(Locale.ROOT);
		if ("USERPAYING".equals(status)) {
			return false;
		}
		return OrderCheckoutTimeoutService.isExplicitChannelPayFailure(status);
	}

	private void releaseOccupyAfterExplicitPayFail(OrderCheckoutSnapshot snap, RuntimeException original) {
		if (checkoutTimeoutService == null || snap == null) {
			return;
		}
		try {
			checkoutTimeoutService.markPayFailedRetryable(snap);
		} catch (RuntimeException releaseEx) {
			if (original != null) {
				original.addSuppressed(releaseEx);
				return;
			}
			throw releaseEx;
		}
	}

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
		out.remove("order_created");
		out.remove("checkout_params");
		out.remove("checkout_order_data");
		out.remove("checkout_action");
		out.remove("old_order_id");
		fillFromSnapshotOrderData(out, snap);
		if (StringUtils.hasText(snap.getOrderDataJson())) {
			out.put("checkout_snapshot_order_data", snap.getOrderDataJson());
		} else {
			out.remove("checkout_snapshot_order_data");
		}
		return out;
	}

	private void fillFromSnapshotOrderData(Map<String, Object> out, OrderCheckoutSnapshot snap) {
		Map<String, Object> orderData = parseOrderData(snap.getOrderDataJson());
		if (!StringUtils.hasText(str(out.get("body")))) {
			String title = str(orderData.get("title"));
			if (StringUtils.hasText(title)) {
				out.put("body", title);
				out.put("detail", title);
			}
		} else if (!StringUtils.hasText(str(out.get("detail")))) {
			out.put("detail", str(out.get("body")));
		}
		if (longVal(out.get("distributor_id")) <= 0L) {
			long distributorId = longVal(orderData.get("distributor_id"));
			if (distributorId > 0L) {
				out.put("distributor_id", distributorId);
			}
		}
		if (longVal(out.get("shop_id")) <= 0L) {
			long shopId = longVal(orderData.get("shop_id"));
			if (shopId > 0L) {
				out.put("shop_id", shopId);
			}
		}
		if (!StringUtils.hasText(str(out.get("mobile")))) {
			String mobile = str(orderData.get("mobile"));
			if (StringUtils.hasText(mobile)) {
				out.put("mobile", mobile);
			}
		}
		if (intVal(out.get("total_fee"), 0) <= 0 && snap.getTotalFee() != null && snap.getTotalFee() > 0) {
			out.put("total_fee", snap.getTotalFee());
		}
		String currentSource = str(out.get("trade_source_type"));
		if (!StringUtils.hasText(currentSource) || "order_pay".equals(currentSource)) {
			String resolvedSource = resolveTradeSourceType(orderData);
			if (StringUtils.hasText(resolvedSource)) {
				out.put("trade_source_type", resolvedSource);
			}
		}
		int pointAmount = intVal(out.get("point_amount"), 0);
		if (pointAmount <= 0) {
			int fromSnapshot = intVal(orderData.get("point_use"), intVal(orderData.get("point"), 0));
			if (fromSnapshot > 0) {
				out.put("point_amount", fromSnapshot);
			}
		}
	}

	private static String resolveTradeSourceType(Map<String, Object> orderData) {
		String orderType = str(orderData.get("order_type"));
		String orderClass = str(orderData.get("order_class"));
		if (StringUtils.hasText(orderType) && StringUtils.hasText(orderClass)) {
			return orderType + "_" + orderClass;
		}
		if (StringUtils.hasText(orderType)) {
			return orderType;
		}
		if (StringUtils.hasText(orderClass)) {
			return orderClass;
		}
		return "";
	}

	private static Map<String, Object> parseOrderData(String raw) {
		if (raw == null || raw.isBlank()) {
			return new LinkedHashMap<>();
		}
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> parsed = FALLBACK_JSON.readValue(raw, LinkedHashMap.class);
			return parsed != null ? parsed : new LinkedHashMap<>();
		} catch (JsonProcessingException e) {
			return new LinkedHashMap<>();
		}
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