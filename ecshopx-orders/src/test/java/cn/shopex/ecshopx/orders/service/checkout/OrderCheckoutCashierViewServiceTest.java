package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutCashierViewServiceTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;

	@InjectMocks private OrderCheckoutCashierViewService service;

	@Test
	void payingSnapshotReturnsCashierFields() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setReservedOrderId(1001L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setTotalFee(1990);
		snap.setPayType("wxpay");
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 1001L)).thenReturn(Optional.of(snap));
		Map<String, Object> view = service.view(1L, 9L, 1001L);
		assertEquals(false, view.get("order_created"));
		assertEquals("1001", String.valueOf(view.get("order_id")));
		assertEquals(1990, view.get("total_fee"));
		assertEquals("wxpay", view.get("pay_type"));
		assertEquals("NOTPAY", view.get("pay_status"));
	}

	@Test
	void retryableOrMissingSnapshotFails() {
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 1001L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.view(1L, 9L, 1001L));
	}

	@Test
	void nonPayingSnapshotFails() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setReservedOrderId(1001L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 1001L)).thenReturn(Optional.of(snap));
		assertThrows(RuntimeException.class, () -> service.view(1L, 9L, 1001L));
	}
}