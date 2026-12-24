package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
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
class OrderCheckoutPayServiceExplicitFailTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@Test
	void paymentLaunchExceptionMarksRetryable() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false))).thenThrow(new ResourceException("积分不足"));
		assertThrows(ResourceException.class, () -> service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData()));
		verify(checkoutTimeoutService).markPayFailedRetryable(snap);
	}

	@Test
	void paymentLaunchExceptionKeepsOriginalErrorWhenReleaseFails() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false))).thenThrow(new ResourceException("积分不足"));
		doThrow(new ResourceException("双来源库存分摊未回写"))
				.when(checkoutTimeoutService)
				.markPayFailedRetryable(snap);
		ResourceException thrown =
				assertThrows(
						ResourceException.class,
						() -> service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData()));
		assertEquals("积分不足", thrown.getMessage());
	}

	@Test
	void userPayingBarcodeDoesNotMarkRetryable() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(
						Map.of(
								"pay_status",
								false,
								"status",
								"USERPAYING",
								"trade_id",
								"T1",
								"msg",
								"支付处理中"));
		service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		verify(checkoutTimeoutService, never()).markPayFailedRetryable(any());
	}

	@Test
	void terminalSyncStatusMarksRetryable() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findFrontByReservedOrderId(1L, 9L, 100L)).thenReturn(Optional.of(snap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("pay_status", false, "status", "PAYERROR", "trade_id", "T1"));
		service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		verify(checkoutTimeoutService).markPayFailedRetryable(snap);
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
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