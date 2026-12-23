package cn.shopex.ecshopx.orders.service.checkout;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutMaterializeServiceTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutMaterializeService.OrderPersistGateway persistGateway;
	@Mock private OrderCheckoutMaterializeService.RefundGateway refundGateway;
	@InjectMocks private OrderCheckoutMaterializeService service;

	@Test
	void validPayingSnapshotCreatesOrderAndConfirms() {
		Trade trade = trade(11L, 100);
		OrderCheckoutSnapshot snap = snap(11L, OrderCheckoutSnapshotStatus.PAYING, 100);
		when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
		service.onPaidTrade(trade);
		verify(persistGateway).persistReservedOrder(snap);
		verify(resourceService).confirmAfterOrder(snap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.ORDERED);
	}

	@Test
	void voidedSnapshotRefundsWithoutCreatingOrder() {
		Trade trade = trade(11L, 100);
		when(snapshotService.requireBySnapshotId(11L))
				.thenReturn(snap(11L, OrderCheckoutSnapshotStatus.VOIDED, 100));
		service.onPaidTrade(trade);
		verify(persistGateway, never()).persistReservedOrder(org.mockito.ArgumentMatchers.any());
		verify(refundGateway).refund(trade);
	}

	private static Trade trade(long snapshotId, int fee) {
		Trade trade = new Trade();
		trade.setTradeId("T1");
		trade.setSnapshotId(snapshotId);
		trade.setPayFee(fee);
		trade.setTotalFee(fee);
		trade.setTradeState("SUCCESS");
		return trade;
	}

	private static OrderCheckoutSnapshot snap(long id, String status, int fee) {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(id);
		snap.setStatus(status);
		snap.setTotalFee(fee);
		snap.setReservedOrderId(100L);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		return snap;
	}
}