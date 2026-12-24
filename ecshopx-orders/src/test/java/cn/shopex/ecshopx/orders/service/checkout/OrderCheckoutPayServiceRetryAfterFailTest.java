package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutPayServiceRetryAfterFailTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@Test
	void retryableSnapshotCannotPayAndNeverReOccupies() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		snap.setTradeId("T-old");
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		assertThrows(RuntimeException.class, () -> service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData()));
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	private static Map<String, Object> checkoutPayData() {
		return Map.of(
				"company_id", 1L,
				"user_id", 9L,
				"order_id", 100L,
				"order_created", false,
				"pay_type", "wxpay",
				"total_fee", 100);
	}
}