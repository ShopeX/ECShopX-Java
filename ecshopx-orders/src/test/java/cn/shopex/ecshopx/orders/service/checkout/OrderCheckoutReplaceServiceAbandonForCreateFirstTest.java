package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.payment.service.orderclose.CloseOutcome;
import cn.shopex.ecshopx.payment.service.orderclose.PaymentChannelClosePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutReplaceServiceAbandonForCreateFirstTest {

	@Mock private PaymentChannelClosePort closePort;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@Mock private TradeMapper tradeMapper;
	@InjectMocks private OrderCheckoutReplaceService service;

	@Test
	void payingSnapshotClosesReleasesAndVoids() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(closePort.closeUnpaidTrade(1L, "alipay", "T1")).thenReturn(CloseOutcome.CLOSED);

		OrderCheckoutReplaceService.AbandonResult result = service.abandonForCreateFirst(oldSnap);

		verify(resourceService).releaseUnconfirmed(oldSnap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
		assertFalse(result.needPopup());
	}

	@Test
	void stillUnpaidDoesNotReleaseOrVoid() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(closePort.closeUnpaidTrade(1L, "alipay", "T1")).thenReturn(CloseOutcome.STILL_UNPAID);

		assertThrows(ResourceException.class, () -> service.abandonForCreateFirst(oldSnap));

		verify(resourceService, never()).releaseUnconfirmed(any());
		verify(snapshotService, never()).markStatus(anyLong(), eq(OrderCheckoutSnapshotStatus.VOIDED));
	}

	@Test
	void alreadyPaidMaterializesAndReturnsPopup() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(closePort.closeUnpaidTrade(1L, "alipay", "T1")).thenReturn(CloseOutcome.ALREADY_PAID);
		Trade trade = new Trade();
		trade.setTradeId("T1");
		when(tradeMapper.selectById("T1")).thenReturn(trade);

		OrderCheckoutReplaceService.AbandonResult result = service.abandonForCreateFirst(oldSnap);

		verify(materializeService).onPaidTrade(trade);
		verify(resourceService, never()).releaseUnconfirmed(oldSnap);
		verify(snapshotService, never()).markStatus(anyLong(), eq(OrderCheckoutSnapshotStatus.VOIDED));
		assertTrue(result.needPopup());
		assertEquals(100L, result.oldOrderId());
	}

	@Test
	void paidWaitOrderDoesNotCloseVoidOrRelease() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setStatus(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);

		ResourceException ex =
				assertThrows(ResourceException.class, () -> service.abandonForCreateFirst(oldSnap));

		assertEquals("支付处理中，请稍后查询", ex.getMessage());
		verify(closePort, never()).closeUnpaidTrade(anyLong(), any(), any());
		verify(resourceService, never()).releaseUnconfirmed(any());
		verify(snapshotService, never()).markStatus(anyLong(), eq(OrderCheckoutSnapshotStatus.VOIDED));
		verify(materializeService, never()).onPaidTrade(any());
	}

	@Test
	void retryableSnapshotClosesAndVoidsWithoutReleasing() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		when(closePort.closeUnpaidTrade(1L, "alipay", "T1")).thenReturn(CloseOutcome.CLOSED);

		service.abandonForCreateFirst(oldSnap);

		verify(closePort).closeUnpaidTrade(1L, "alipay", "T1");
		verify(resourceService, never()).releaseUnconfirmed(any());
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
	}

	@Test
	void timedOutSnapshotClosesAndVoidsWithoutReleasing() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setStatus(OrderCheckoutSnapshotStatus.TIMED_OUT);
		when(closePort.closeUnpaidTrade(1L, "alipay", "T1")).thenReturn(CloseOutcome.CLOSED);

		service.abandonForCreateFirst(oldSnap);

		verify(closePort).closeUnpaidTrade(1L, "alipay", "T1");
		verify(resourceService, never()).releaseUnconfirmed(any());
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setPayType("alipay");
		snap.setTradeId("T1");
		snap.setReservedOrderId(100L);
		snap.setTotalFee(1990);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}
}
