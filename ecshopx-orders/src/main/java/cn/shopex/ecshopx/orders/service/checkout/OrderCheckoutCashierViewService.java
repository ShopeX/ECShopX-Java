package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutCashierViewService {

	private static final String CHECKOUT_STALE_MESSAGE = "结算已失效，请重新提交结算";

	private final OrderCheckoutSnapshotService snapshotService;

	public OrderCheckoutCashierViewService(OrderCheckoutSnapshotService snapshotService) {
		this.snapshotService = snapshotService;
	}

	public Map<String, Object> view(long companyId, long userId, long reservedOrderId) {
		OrderCheckoutSnapshot snap =
				snapshotService
						.findFrontByReservedOrderId(companyId, userId, reservedOrderId)
						.orElseThrow(() -> new ResourceException(CHECKOUT_STALE_MESSAGE));
		if (!OrderCheckoutSnapshotStatus.PAYING.equals(snap.getStatus())) {
			throw new ResourceException(CHECKOUT_STALE_MESSAGE);
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_id", String.valueOf(snap.getReservedOrderId()));
		out.put("order_created", Boolean.FALSE);
		out.put("total_fee", snap.getTotalFee());
		out.put("pay_type", snap.getPayType());
		out.put("pay_status", "NOTPAY");
		return out;
	}
}