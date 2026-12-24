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
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutSubmitServicePaidPopupTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrderValiditySettingRedisReadService validitySettingReadService;
	@InjectMocks private OrderCheckoutSubmitService service;

	@Test
	void alreadyPaidOnResubmitReturnsPopup() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setTradeId("T1");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.popup(1001L, snap));
		Map<String, Object> out = service.submitFront(1L, 9L, "wxpay", 2990, "{}", "{}", "", null);
		assertEquals(true, out.get("need_popup"));
		assertEquals("1001", String.valueOf(out.get("old_order_id")));
		assertFalse(out.containsKey("actions"));
	}

	@Test
	void continuePayCreatesNewSnapshotAndReturnsNewReservedOrderId() {
		OrderCheckoutSnapshot neu = payingSnap();
		neu.setSnapshotId(12L);
		neu.setReservedOrderId(1002L);
		when(replaceService.createPayingSnapshotForContinuePay(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(neu);
		Map<String, Object> out =
				service.submitFront(1L, 9L, "wxpay", 2990, "{}", "{}", "continue_pay", 1001L);
		assertEquals("1002", String.valueOf(out.get("order_id")));
		assertEquals(false, out.get("order_created"));
		verify(snapshotService)
				.voidTimedOutExcept(
						1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, neu.getSnapshotId());
		verify(replaceService, never()).repay(any(), any());
	}

	@Test
	void continuePayOccupyFailureReturnsCheckoutContinueBlocked() {
		when(replaceService.createPayingSnapshotForContinuePay(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenThrow(new ResourceException("商品库存不足"));
		Map<String, Object> out =
				service.submitFront(1L, 9L, "wxpay", 2990, "{}", "{}", "continue_pay", 1001L);
		assertEquals("1001", String.valueOf(out.get("old_order_id")));
		assertTrue(Boolean.TRUE.equals(out.get("checkout_continue_blocked")));
	}

	@Test
	void continuePayNonResourceErrorPropagates() {
		when(replaceService.createPayingSnapshotForContinuePay(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenThrow(new IllegalStateException("Invalid checkout payload"));
		assertThrows(
				IllegalStateException.class,
				() -> service.submitFront(1L, 9L, "wxpay", 2990, "{}", "{}", "continue_pay", 1001L));
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setReservedOrderId(1001L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}
}