package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutPayServicePaidPopupTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrdersPaymentDoPaymentService paymentService;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutPayService service;

	@Test
	void repayPopupReturnsActionsAndStringOldOrderId() {
		OrderCheckoutSnapshot paying = payingSnapWithTrade();
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(paying);
		when(replaceService.repay(any(), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.popup(100L, paying));
		Map<String, Object> result =
				service.payFrontCheckout(Map.of("company_id", 1L), checkoutPayData());
		assertTrue(Boolean.TRUE.equals(result.get("need_popup")));
		assertEquals("100", result.get("old_order_id"));
		assertEquals(
				List.of("continue_pay", "view_old_order"), result.get("actions"));
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	@Test
	void viewOldOrderReturnsOrderIdWithoutPayment() {
		Map<String, Object> payData = checkoutPayData();
		payData.put("checkout_action", "view_old_order");
		payData.put("old_order_id", "100");
		Map<String, Object> result = service.payFrontCheckout(Map.of("company_id", 1L), payData);
		assertEquals("100", result.get("order_id"));
		assertEquals("100", result.get("old_order_id"));
		assertFalse(result.containsKey("need_popup"));
		verify(snapshotService, never())
				.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any());
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	@Test
	void continuePaySkipsRepayAndLaunchesPayment() {
		OrderCheckoutSnapshot neu = payingSnap();
		when(replaceService.createPayingSnapshotForContinuePay(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(neu);
		when(paymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(Map.of("trade_id", "T2"));
		Map<String, Object> payData = checkoutPayData();
		payData.put("checkout_action", "continue_pay");
		payData.put("old_order_id", "100");
		Map<String, Object> result =
				service.payFrontCheckout(Map.of("company_id", 1L), payData);
		verify(replaceService, never()).repay(any(), any());
		verify(replaceService)
				.createPayingSnapshotForContinuePay(
						eq(1L),
						eq(9L),
						eq(OrderCheckoutSnapshotStatus.SCOPE_FRONT),
						eq("wxpay"),
						eq(100),
						anyLong(),
						any(),
						any());
		assertEquals("T2", result.get("trade_id"));
	}

	@Test
	void continuePayOccupyFailureReturnsOldOrderBlocked() {
		when(replaceService.createPayingSnapshotForContinuePay(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenThrow(new ResourceException("商品库存不足"));
		Map<String, Object> payData = checkoutPayData();
		payData.put("checkout_action", "continue_pay");
		payData.put("old_order_id", "100");
		Map<String, Object> result =
				service.payFrontCheckout(Map.of("company_id", 1L), payData);
		assertEquals("100", result.get("old_order_id"));
		assertTrue(Boolean.TRUE.equals(result.get("checkout_continue_blocked")));
		verify(paymentService, never()).doPayment(any(), any(), eq(false));
	}

	@Test
	void continuePayNonResourceErrorPropagates() {
		when(replaceService.createPayingSnapshotForContinuePay(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenThrow(new IllegalStateException("Invalid checkout payload"));
		Map<String, Object> payData = checkoutPayData();
		payData.put("checkout_action", "continue_pay");
		payData.put("old_order_id", "100");
		assertThrows(
				IllegalStateException.class,
				() -> service.payFrontCheckout(Map.of("company_id", 1L), payData));
	}

	private static OrderCheckoutSnapshot payingSnapWithTrade() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setTradeId("T1");
		return snap;
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}

	private static Map<String, Object> checkoutPayData() {
		return new java.util.LinkedHashMap<>(
				Map.of(
						"company_id",
						1L,
						"user_id",
						9L,
						"pay_type",
						"wxpay",
						"total_fee",
						100,
						"checkout_params",
						Map.of(),
						"checkout_order_data",
						Map.of("total_fee", 100, "fingerprint", "B")));
	}
}