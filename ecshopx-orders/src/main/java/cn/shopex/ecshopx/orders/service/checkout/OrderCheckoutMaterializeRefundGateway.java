package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutMaterializeService.RefundGateway;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OrderCheckoutMaterializeRefundGateway implements RefundGateway {

	private final OrderCheckoutSnapshotService snapshotService;
	private final AftersalesRefundService aftersalesRefundService;
	private final ObjectMapper objectMapper;

	public OrderCheckoutMaterializeRefundGateway(
			OrderCheckoutSnapshotService snapshotService,
			AftersalesRefundService aftersalesRefundService,
			ObjectMapper objectMapper) {
		this.snapshotService = snapshotService;
		this.aftersalesRefundService = aftersalesRefundService;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
	}

	@Override
	public void refund(Trade trade) {
		if (trade == null || trade.getSnapshotId() == null || trade.getSnapshotId() <= 0L) {
			return;
		}
		OrderCheckoutSnapshot snap = snapshotService.requireBySnapshotId(trade.getSnapshotId());
		Map<String, Object> order = orderMapFromSnapshot(snap);
		Map<String, Object> tradeRow = tradeRowFrom(trade);
		aftersalesRefundService.createAbnormalTradeRefund(
				order, tradeRow, AftersalesRefundService.REFUND_STATUS_PAY_AFTER_CANCEL);
	}

	private Map<String, Object> orderMapFromSnapshot(OrderCheckoutSnapshot snap) {
		Map<String, Object> order = new LinkedHashMap<>();
		order.put("company_id", snap.getCompanyId());
		order.put("order_id", snap.getReservedOrderId());
		order.put("user_id", snap.getUserId());
		mergeJson(snap.getOrderDataJson(), order);
		if (!order.containsKey("shop_id")) {
			order.put("shop_id", longVal(order.get("distributor_id")));
		}
		if (!order.containsKey("distributor_id")) {
			order.put("distributor_id", 0L);
		}
		if (!order.containsKey("freight_type")) {
			order.put("freight_type", "cash");
		}
		return order;
	}

	private static Map<String, Object> tradeRowFrom(Trade trade) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("trade_id", trade.getTradeId());
		row.put("pay_type", trade.getPayType());
		row.put("pay_fee", OrderCheckoutMaterializeService.paidAmount(trade));
		row.put("fee_type", trade.getFeeType());
		row.put("cur_fee_type", trade.getCurFeeType());
		row.put("cur_fee_rate", trade.getCurFeeRate());
		row.put("cur_fee_symbol", trade.getCurFeeSymbol());
		row.put("merchant_id", trade.getMerchantId());
		return row;
	}

	private void mergeJson(String raw, Map<String, Object> target) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		try {
			Map<String, Object> parsed =
					objectMapper.readValue(raw, new TypeReference<LinkedHashMap<String, Object>>() {});
			if (parsed != null) {
				target.putAll(parsed);
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Invalid checkout snapshot JSON", ex);
		}
	}

	private static long longVal(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}