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
class OrderCheckoutPresaleAndLocalPayTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutMaterializeService.OrderPersistGateway persistGateway;
	@Mock private OrderCheckoutMaterializeService.RefundGateway refundGateway;
	@InjectMocks private OrderCheckoutMaterializeCommitService commitService;

	@Test
	void presaleDepositCreatesOrderWithoutConfirmingAssets() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setTotalFee(200);
		snap.setReservedOrderId(100L);
		snap.setOrderDataJson("{\"is_presale\":1,\"presale_pay_stage\":\"deposit\"}");
		commitService.materializeFromOccupied(snap);
		verify(persistGateway).persistReservedOrder(snap);
		verify(resourceService, never()).confirmAfterOrder(snap);
	}

	@Test
	void presaleFullPayStillConfirmsAssets() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(12L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setTotalFee(1000);
		snap.setReservedOrderId(101L);
		snap.setOrderDataJson("{\"is_presale\":1,\"presale_type\":\"full\"}");
		commitService.materializeFromOccupied(snap);
		verify(persistGateway).persistReservedOrder(snap);
		verify(resourceService).confirmAfterOrder(snap);
	}
}