package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.payment.service.orderclose.CloseOutcome;
import cn.shopex.ecshopx.payment.service.orderclose.PaymentChannelClosePort;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutReplaceServiceTest {

	@Mock private PaymentChannelClosePort closePort;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@InjectMocks private OrderCheckoutReplaceService service;

	@Test
	void unchangedContentDoesNotCloseTrade() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("total_fee", 100, "fingerprint", "A", "receiver_address", "new"));
		verify(closePort, never()).closeUnpaidTrade(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
		assertEquals(11L, result.snapshot().getSnapshotId());
		assertFalse(result.needPopup());
	}

	@Test
	void changedFeeClosesThenCreatesNewSnapshot() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.CLOSED);
		OrderCheckoutSnapshot neu = snap(12L, 80, "B");
		when(snapshotService.createPayingSnapshot(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
				.thenReturn(neu);
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("total_fee", 80, "fingerprint", "B"));
		verify(resourceService).releaseUnconfirmed(oldSnap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
		assertEquals(12L, result.snapshot().getSnapshotId());
	}

	private static OrderCheckoutSnapshot snap(long id, int fee, String fingerprint) {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(id);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setPayType("wxpay");
		snap.setTradeId("T1");
		snap.setTotalFee(fee);
		snap.setOrderDataJson("{\"fingerprint\":\"" + fingerprint + "\"}");
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}
}