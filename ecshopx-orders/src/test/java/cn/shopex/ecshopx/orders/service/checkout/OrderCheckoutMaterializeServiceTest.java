package cn.shopex.ecshopx.orders.service.checkout;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
	@Mock private OrderCheckoutMaterializeCommitService commitService;
	@InjectMocks private OrderCheckoutMaterializeService service;

	@Test
	void validPayingSnapshotCreatesOrderAndConfirms() {
		Trade trade = trade(11L, 100);
		OrderCheckoutSnapshot snap = snap(11L, OrderCheckoutSnapshotStatus.PAYING, 100);
		when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
		service.onPaidTrade(trade);
		verify(commitService).materializeFromOccupied(snap);
	}

	@Test
	void voidedSnapshotRefundsWithoutCreatingOrder() {
		Trade trade = trade(11L, 100);
		when(snapshotService.requireBySnapshotId(11L))
				.thenReturn(snap(11L, OrderCheckoutSnapshotStatus.VOIDED, 100));
		service.onPaidTrade(trade);
		verify(commitService, never()).materializeFromOccupied(any());
		verify(commitService).refundTrade(trade, 11L, OrderCheckoutSnapshotStatus.REFUNDED);
	}

	@Test
	void amountMismatchRefundsWithoutMaterializing() {
		Trade trade = trade(11L, 100);
		trade.setPayFee(80);
		when(snapshotService.requireBySnapshotId(11L))
				.thenReturn(snap(11L, OrderCheckoutSnapshotStatus.PAYING, 100));
		service.onPaidTrade(trade);
		verify(commitService).refundTrade(trade, 11L, OrderCheckoutSnapshotStatus.REFUNDED);
		verify(commitService, never()).materializeFromOccupied(any());
	}

	@Test
	void presaleDepositPayAmountMatchesSnapshotTotalWithoutRefund() {
		Trade trade = trade(11L, 200);
		trade.setPayFee(200);
		when(snapshotService.requireBySnapshotId(11L))
				.thenReturn(snap(11L, OrderCheckoutSnapshotStatus.PAYING, 200));
		service.onPaidTrade(trade);
		verify(commitService).materializeFromOccupied(any());
		verify(commitService, never()).refundTrade(any(), eq(11L), any());
	}

	@Test
	void presaleDepositPayFeeMatchesSnapshotWhenOrderTotalHigher() {
		Trade trade = trade(11L, 200);
		trade.setPayFee(200);
		trade.setTotalFee(1000);
		OrderCheckoutSnapshot snap = snap(11L, OrderCheckoutSnapshotStatus.PAYING, 200);
		snap.setOrderDataJson(
				"{\"is_presale\":1,\"presale_pay_stage\":\"deposit\",\"total_fee\":1000}");
		when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
		service.onPaidTrade(trade);
		verify(commitService).materializeFromOccupied(snap);
		verify(commitService, never()).refundTrade(any(), eq(11L), any());
	}

	@Test
	void timedOutSnapshotReoccupiesAndMaterializes() {
		Trade trade = trade(11L, 100);
		OrderCheckoutSnapshot snap = snap(11L, OrderCheckoutSnapshotStatus.TIMED_OUT, 100);
		when(snapshotService.requireBySnapshotId(11L)).thenReturn(snap);
		service.onPaidTrade(trade);
		verify(commitService).materializeAfterReoccupy(snap);
		verify(commitService, never()).refundTrade(eq(trade), eq(11L), any());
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