package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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
class OrderCheckoutSubmitServiceResubmitTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrderValiditySettingRedisReadService validitySettingReadService;
	@InjectMocks private OrderCheckoutSubmitService service;

	@Test
	void concurrentSecondSubmitReusesExistingPayingSnapshotWithoutSecondOccupy() {
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(snap));
		Map<String, Object> out = service.submitFront(1L, 9L, "wxpay", 1990, "{}", "{}", "", null);
		assertEquals("1001", String.valueOf(out.get("order_id")));
		verify(resourceService, never()).occupy(any());
		verify(snapshotService, never())
				.createPayingSnapshot(anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any());
	}

	@Test
	void unchangedPayingSnapshotReusesReservedOrderIdWithoutClose() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setTradeId("T1");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(snap));
		Map<String, Object> out = service.submitFront(1L, 9L, "wxpay", 1990, "{}", "{}", "", null);
		assertEquals("1001", String.valueOf(out.get("order_id")));
		verify(resourceService, never()).occupy(any());
	}

	@Test
	void materialChangeReturnsNewReservedOrderId() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setTradeId("T1");
		OrderCheckoutSnapshot newSnap = payingSnap();
		newSnap.setSnapshotId(12L);
		newSnap.setReservedOrderId(1002L);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.repay(eq(oldSnap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(newSnap));
		Map<String, Object> out = service.submitFront(1L, 9L, "wxpay", 2990, "{}", "{}", "", null);
		assertEquals("1002", String.valueOf(out.get("order_id")));
	}

	@Test
	void closeFailureKeepsOldSnapshot() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setTradeId("T1");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		when(replaceService.repay(eq(snap), any()))
				.thenThrow(new ResourceException("关闭旧支付失败，请稍后重试"));
		assertThrows(
				ResourceException.class,
				() -> service.submitFront(1L, 9L, "wxpay", 2990, "{}", "{}", "", null));
		verify(snapshotService, never()).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
	}

	@Test
	void payFailedRetryableReoccupiesSameSnapshotWhenUnchanged() {
		OrderCheckoutSnapshot snap = payingSnap();
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		when(replaceService.repay(eq(snap), any()))
				.thenReturn(OrderCheckoutReplaceService.ReplaceResult.ok(snap));
		Map<String, Object> out = service.submitFront(1L, 9L, "wxpay", 1990, "{}", "{}", "", null);
		verify(resourceService).occupy(snap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.PAYING);
		assertEquals("1001", String.valueOf(out.get("order_id")));
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setScope(OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setReservedOrderId(1001L);
		snap.setPayType("wxpay");
		snap.setTotalFee(1990);
		return snap;
	}
}