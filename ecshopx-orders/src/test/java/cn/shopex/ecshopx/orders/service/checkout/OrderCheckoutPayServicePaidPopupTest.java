package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutPayServicePaidPopupTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@Test
	void checkoutActionWithoutOrderCreatedIsRejected() {
		Map<String, Object> payData = new java.util.LinkedHashMap<>(checkoutPayData());
		payData.put("checkout_action", "view_old_order");
		payData.put("old_order_id", "100");
		assertThrows(
				RuntimeException.class, () -> service.payFrontCheckout(Map.of("company_id", 1L), payData));
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	@Test
	void continuePayActionWithoutOrderCreatedIsRejected() {
		Map<String, Object> payData = checkoutPayData();
		payData.put("checkout_action", "continue_pay");
		payData.put("old_order_id", "100");
		assertThrows(
				RuntimeException.class, () -> service.payFrontCheckout(Map.of("company_id", 1L), payData));
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	private static Map<String, Object> checkoutPayData() {
		return new java.util.LinkedHashMap<>(
				Map.of(
						"company_id", 1L,
						"user_id", 9L,
						"pay_type", "wxpay",
						"total_fee", 100,
						"checkout_params", Map.of(),
						"checkout_order_data", Map.of("total_fee", 100)));
	}
}