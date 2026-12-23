package cn.shopex.ecshopx.orders.service.checkout;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutMaterializePersistRouterTest {

	@Mock private OrderCheckoutMaterializePersistGateway frontPersistGateway;
	@Mock private OrderCheckoutShopadminMaterializePersistGateway shopadminPersistGateway;
	@InjectMocks private OrderCheckoutMaterializePersistRouter router;

	@Test
	void shopadminScopeUsesShopadminPersistGateway() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setScope(OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN);
		router.persistReservedOrder(snap);
		verify(shopadminPersistGateway).persistReservedOrder(snap);
		verify(frontPersistGateway, never()).persistReservedOrder(snap);
	}

	@Test
	void frontScopeUsesFrontPersistGateway() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setScope(OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		router.persistReservedOrder(snap);
		verify(frontPersistGateway).persistReservedOrder(snap);
		verify(shopadminPersistGateway, never()).persistReservedOrder(snap);
	}
}