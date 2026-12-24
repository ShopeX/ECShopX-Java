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
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.payment.service.orderclose.CloseOutcome;
import cn.shopex.ecshopx.payment.service.orderclose.PaymentChannelClosePort;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutReplaceServiceTest {

	@Mock private PaymentChannelClosePort closePort;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@Mock private TradeMapper tradeMapper;
	@InjectMocks private OrderCheckoutReplaceService service;

	@Test
	void unchangedContentDoesNotCloseTrade() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("total_fee", 100, "fingerprint", "A", "receiver_address", "new"));
		verify(closePort, never()).closeUnpaidTrade(anyLong(), any(), any());
		ArgumentCaptor<String> orderDataCaptor = ArgumentCaptor.forClass(String.class);
		verify(snapshotService).updateOrderDataJson(eq(11L), orderDataCaptor.capture());
		String orderDataJson = orderDataCaptor.getValue();
		assertTrue(orderDataJson.contains("\"fingerprint\":\"A\""));
		assertTrue(orderDataJson.contains("\"receiver_address\":\"new\""));
		assertTrue(orderDataJson.contains("\"total_fee\":100"));
		assertEquals(11L, result.snapshot().getSnapshotId());
		assertFalse(result.needPopup());
	}

	@Test
	void changedFeeClosesThenCreatesNewSnapshot() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.CLOSED);
		OrderCheckoutSnapshot neu = snap(12L, 80, "B");
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(neu);
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("total_fee", 80, "fingerprint", "B"));
		verify(resourceService).releaseUnconfirmed(oldSnap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
		verify(resourceService).occupy(neu);
		assertEquals(12L, result.snapshot().getSnapshotId());
	}

	@Test
	void stillUnpaidDoesNotReleaseOrVoidOldSnapshot() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.STILL_UNPAID);
		assertThrows(
				ResourceException.class,
				() -> service.repay(oldSnap, Map.of("total_fee", 80, "fingerprint", "B")));
		verify(resourceService, never()).releaseUnconfirmed(any());
		verify(snapshotService, never()).markStatus(anyLong(), eq(OrderCheckoutSnapshotStatus.VOIDED));
		verify(snapshotService, never())
				.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any());
	}

	@Test
	void alreadyPaidMaterializesAndReturnsPopup() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		oldSnap.setReservedOrderId(100L);
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.ALREADY_PAID);
		Trade trade = new Trade();
		trade.setTradeId("T1");
		when(tradeMapper.selectById("T1")).thenReturn(trade);
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("total_fee", 80, "fingerprint", "B"));
		verify(materializeService).onPaidTrade(trade);
		verify(resourceService, never()).releaseUnconfirmed(oldSnap);
		assertTrue(result.needPopup());
		assertEquals(100L, result.oldOrderId());
	}

	@Test
	void alreadyPaidWithoutTradeFailsClosed() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.ALREADY_PAID);
		when(tradeMapper.selectById("T1")).thenReturn(null);
		assertThrows(
				ResourceException.class,
				() -> service.repay(oldSnap, Map.of("total_fee", 80, "fingerprint", "B")));
		verify(materializeService, never()).onPaidTrade(ArgumentMatchers.any());
	}

	@Test
	void newSnapshotPersistsCurrentCheckoutParams() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		oldSnap.setParamsJson("{\"items\":[{\"item_id\":1,\"num\":1}]}");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.CLOSED);
		OrderCheckoutSnapshot neu = snap(12L, 80, "B");
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(neu);
		Map<String, Object> currentParams =
				Map.of("items", List.of(Map.of("item_id", 2, "num", 3)));
		service.repay(
				oldSnap,
				Map.of(
						"checkout_params",
						currentParams,
						"total_fee",
						80,
						"fingerprint",
						"B",
						"pay_type",
						"wxpay"));
		ArgumentCaptor<String> paramsCaptor = ArgumentCaptor.forClass(String.class);
		verify(snapshotService)
				.createPayingSnapshot(
						anyLong(),
						anyLong(),
						any(),
						any(),
						anyInt(),
						anyLong(),
						paramsCaptor.capture(),
						any());
		assertTrue(paramsCaptor.getValue().contains("\"item_id\":2"));
		assertTrue(paramsCaptor.getValue().contains("\"num\":3"));
	}

	@Test
	void differentDistributorIdIsMaterialReplace() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		oldSnap.setOrderDataJson("{\"fingerprint\":\"A\",\"distributor_id\":1,\"items\":[{\"item_id\":1,\"num\":1}]}");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.CLOSED);
		OrderCheckoutSnapshot neu = snap(12L, 100, "A");
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(neu);
		service.repay(
				oldSnap,
				Map.of("total_fee", 100, "fingerprint", "A", "distributor_id", 2, "items", List.of(Map.of("item_id", 1, "num", 1))));
		verify(closePort).closeUnpaidTrade(1L, "wxpay", "T1");
		verify(resourceService).occupy(neu);
	}

	@Test
	void sameDistributorAddressOnlyIsNonMaterial() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		oldSnap.setOrderDataJson(
				"{\"fingerprint\":\"A\",\"distributor_id\":1,\"items\":[{\"item_id\":1,\"num\":1}]}");
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(
						oldSnap,
						Map.of(
								"total_fee",
								100,
								"fingerprint",
								"A",
								"distributor_id",
								1,
								"receiver_address",
								"new addr",
								"items",
								List.of(Map.of("item_id", 1, "num", 1))));
		verify(closePort, never()).closeUnpaidTrade(anyLong(), any(), any());
		assertFalse(result.needPopup());
		assertEquals(11L, result.snapshot().getSnapshotId());
	}

	@Test
	void unchangedRepayKeepsPersistedDualSplit() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		oldSnap.setOrderDataJson(
				"{\"fingerprint\":\"A\",\"distributor_id\":1,\"items\":[{\"item_id\":6773,\"num\":2,"
						+ "\"order_item_type\":\"normal\",\"store_pool_num\":1,\"store_pool_split_persisted\":true}]}");
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(
						oldSnap,
						Map.of(
								"total_fee",
								100,
								"fingerprint",
								"A",
								"distributor_id",
								1,
								"receiver_address",
								"new addr",
								"items",
								List.of(Map.of("item_id", 6773, "num", 2, "order_item_type", "normal"))));
		ArgumentCaptor<String> orderDataCaptor = ArgumentCaptor.forClass(String.class);
		verify(snapshotService).updateOrderDataJson(eq(11L), orderDataCaptor.capture());
		String orderDataJson = orderDataCaptor.getValue();
		assertTrue(orderDataJson.contains("\"store_pool_num\":1"));
		assertTrue(orderDataJson.contains("\"store_pool_split_persisted\":true"));
		assertTrue(orderDataJson.contains("\"receiver_address\":\"new addr\""));
		assertEquals(11L, result.snapshot().getSnapshotId());
	}

	@Test
	void payFailedRetryablePayTypeChangeVoidsOldSnapshotWithoutSecondRelease() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		oldSnap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.CLOSED);
		OrderCheckoutSnapshot neu = snap(12L, 100, "A");
		neu.setPayType("alipay");
		when(snapshotService.createPayingSnapshot(
						eq(1L),
						eq(9L),
						any(),
						eq("alipay"),
						eq(100),
						anyLong(),
						any(),
						any()))
				.thenReturn(neu);
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("pay_type", "alipay", "total_fee", 100, "fingerprint", "A"));
		verify(resourceService, never()).releaseUnconfirmed(oldSnap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
		verify(resourceService).occupy(neu);
		assertEquals(12L, result.snapshot().getSnapshotId());
	}

	@Test
	void payTypeChangeIsMaterialAndClosesOldTrade() {
		OrderCheckoutSnapshot oldSnap = snap(11L, 100, "A");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.CLOSED);
		OrderCheckoutSnapshot neu = snap(12L, 100, "A");
		neu.setPayType("alipay");
		when(snapshotService.createPayingSnapshot(
						eq(1L),
						eq(9L),
						any(),
						eq("alipay"),
						eq(100),
						anyLong(),
						any(),
						any()))
				.thenReturn(neu);
		service.repay(oldSnap, Map.of("pay_type", "alipay", "total_fee", 100, "fingerprint", "A"));
		verify(closePort).closeUnpaidTrade(1L, "wxpay", "T1");
		verify(resourceService).occupy(neu);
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