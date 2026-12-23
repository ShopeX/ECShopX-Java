package cn.shopex.ecshopx.orders.service.checkout;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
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
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@Test
	void retryAfterPayFailureReOccupiesBeforePayment() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		snap.setTradeId("T-old");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(snap));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T-new", "code_url", "weixin://wxpay/bizpayurl"));
		service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.PAYING);
		verify(resourceService).occupy(snap);
	}

	@Test
	void retryAfterPayFailureAppliesCurrentPageBeforeOccupy() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		snap.setTradeId("T-old");
		snap.setTotalFee(100);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(java.util.Optional.of(snap));
		OrderCheckoutSnapshot updated = new OrderCheckoutSnapshot();
		updated.setSnapshotId(11L);
		updated.setReservedOrderId(100L);
		updated.setOrderDataJson("{\"coupon_codes\":[\"NEW\"]}");
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(updated));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T-new"));
		Map<String, Object> payData = new java.util.LinkedHashMap<>(checkoutPayData());
		payData.put(
				"checkout_order_data",
				Map.of("total_fee", 100, "coupon_codes", java.util.List.of("NEW")));
		service.payFrontCheckout(Map.of("company_id", 1L), payData);
		verify(replaceService).repay(eq(snap), any());
		verify(resourceService).occupy(updated);
	}

	@Test
	void retryAfterPayFailureMaterialChangeUsesNewSnapshotNotStaleJson() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		snap.setOrderDataJson("{\"fingerprint\":\"OLD\"}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(java.util.Optional.of(snap));
		OrderCheckoutSnapshot neu = new OrderCheckoutSnapshot();
		neu.setSnapshotId(12L);
		neu.setReservedOrderId(101L);
		neu.setOrderDataJson("{\"fingerprint\":\"NEW\"}");
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(neu));
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T-new"));
		service.payFrontCheckout(
				Map.of("company_id", 1L),
				Map.of(
						"company_id", 1L,
						"user_id", 9L,
						"pay_type", "wxpay",
						"total_fee", 100,
						"checkout_params", Map.of(),
						"checkout_order_data", Map.of("total_fee", 100, "fingerprint", "NEW")));
		verify(resourceService, never()).occupy(snap);
		verify(resourceService, never()).occupy(neu);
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