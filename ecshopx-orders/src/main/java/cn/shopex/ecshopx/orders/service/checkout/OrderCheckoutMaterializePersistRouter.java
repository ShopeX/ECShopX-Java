package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutMaterializeService.OrderPersistGateway;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class OrderCheckoutMaterializePersistRouter implements OrderPersistGateway {

	private final OrderCheckoutMaterializePersistGateway frontPersistGateway;
	private final OrderCheckoutShopadminMaterializePersistGateway shopadminPersistGateway;

	public OrderCheckoutMaterializePersistRouter(
			OrderCheckoutMaterializePersistGateway frontPersistGateway,
			OrderCheckoutShopadminMaterializePersistGateway shopadminPersistGateway) {
		this.frontPersistGateway = frontPersistGateway;
		this.shopadminPersistGateway = shopadminPersistGateway;
	}

	@Override
	public void persistReservedOrder(OrderCheckoutSnapshot snap) {
		if (snap != null && OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN.equals(trim(snap.getScope()))) {
			shopadminPersistGateway.persistReservedOrder(snap);
			return;
		}
		frontPersistGateway.persistReservedOrder(snap);
	}

	private static String trim(String raw) {
		return raw == null ? "" : raw.trim();
	}
}