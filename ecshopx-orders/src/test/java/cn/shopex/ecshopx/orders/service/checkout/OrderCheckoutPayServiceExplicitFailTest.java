package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@Test
	void paymentLaunchExceptionReleasesOccupy() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
		when(paymentService.doPayment(any(), any(), eq(false))).thenThrow(new ResourceException("积分不足"));
		assertThrows(ResourceException.class, () -> service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData()));
		verify(checkoutTimeoutService).markPayFailedRetryable(snap);
	}

	@Test
	void userPayingBarcodeDoesNotReleaseOccupy() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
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
	void terminalSyncStatusReleasesOccupy() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(anyLong(), anyLong(), any())).thenReturn(Optional.empty());
		when(snapshotService.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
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
				"pay_type", "wxpay",
				"total_fee", 100,
				"checkout_params", Map.of(),
				"checkout_order_data", Map.of("total_fee", 100));
	}
}