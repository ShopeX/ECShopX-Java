package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutResourceService {

	private final OrderStockResourcePort stockPort;
	private final OrderCouponResourcePort couponPort;
	private final OrderPointResourcePort pointPort;
	private final OrderQuotaResourcePort quotaPort;
	private final OrderResourceLineFactory lineFactory;
	private final ObjectMapper objectMapper;

	public OrderCheckoutResourceService(
			OrderStockResourcePort stockPort,
			OrderCouponResourcePort couponPort,
			OrderPointResourcePort pointPort,
			OrderQuotaResourcePort quotaPort,
			OrderResourceLineFactory lineFactory,
			ObjectMapper objectMapper) {
		this.stockPort = stockPort;
		this.couponPort = couponPort;
		this.pointPort = pointPort;
		this.quotaPort = quotaPort;
		this.lineFactory = lineFactory;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
	}

	public void occupy(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = restoreState(snap);
		List<OrderResourceLine> lines = lineFactory.fromCreateParams(state);
		List<String> codes = lineFactory.couponCodesOf(state);
		int point = lineFactory.pointOf(state);
		long companyId = snap.getCompanyId();
		long userId = snap.getUserId();
		long orderId = snap.getReservedOrderId();
		boolean stockOk = false;
		boolean couponOk = false;
		boolean pointOk = false;
		try {
			stockPort.freezeStock(companyId, orderId, lines);
			stockOk = true;
			couponPort.freezeCoupon(companyId, userId, orderId, codes);
			couponOk = true;
			pointPort.freezePoint(companyId, userId, orderId, point);
			pointOk = true;
			quotaPort.reserveQuota(companyId, userId, orderId, lines);
		} catch (RuntimeException ex) {
			if (pointOk) {
				pointPort.releasePoint(companyId, userId, orderId, point, false);
			}
			if (couponOk) {
				couponPort.releaseCoupon(companyId, userId, orderId, false);
			}
			if (stockOk) {
				stockPort.releaseStock(companyId, orderId, lines);
			}
			throw ex;
		}
	}

	public void releaseUnconfirmed(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = restoreState(snap);
		List<OrderResourceLine> lines = lineFactory.fromCreateParams(state);
		stockPort.releaseStock(snap.getCompanyId(), snap.getReservedOrderId(), lines);
		couponPort.releaseCoupon(snap.getCompanyId(), snap.getUserId(), snap.getReservedOrderId(), false);
		pointPort.releasePoint(
				snap.getCompanyId(),
				snap.getUserId(),
				snap.getReservedOrderId(),
				lineFactory.pointOf(state),
				false);
		quotaPort.releaseQuota(snap.getCompanyId(), snap.getUserId(), snap.getReservedOrderId(), lines);
	}

	public void confirmAfterOrder(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = restoreState(snap);
		couponPort.confirmCoupon(snap.getCompanyId(), snap.getUserId(), snap.getReservedOrderId());
		pointPort.confirmPoint(
				snap.getCompanyId(),
				snap.getUserId(),
				snap.getReservedOrderId(),
				lineFactory.pointOf(state));
		quotaPort.confirmQuota(snap.getCompanyId(), snap.getReservedOrderId());
	}

	private NormalOrderCreateState restoreState(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = new NormalOrderCreateState();
		mergeJson(snap.getParamsJson(), state.getParams());
		mergeJson(snap.getOrderDataJson(), state.getOrderData());
		long orderId = snap.getReservedOrderId();
		state.getOrdersInsertResult().put("order_id", orderId);
		return state;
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
}