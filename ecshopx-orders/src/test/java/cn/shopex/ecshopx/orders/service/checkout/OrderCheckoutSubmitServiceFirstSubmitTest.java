package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutSubmitServiceFirstSubmitTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutReplaceService replaceService;
	@Mock private OrderValiditySettingRedisReadService validitySettingReadService;
	@InjectMocks private OrderCheckoutSubmitService service;

	@Test
	void firstSubmitCreatesPayingSnapshotOccupiesAndReturnsReservedOrderId() {
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.empty());
		when(validitySettingReadService.getOrderSetting(1L))
				.thenReturn(Map.of("order_cancel_time", 15));
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
		long before = Instant.now().getEpochSecond();
		Map<String, Object> out =
				service.submitFront(1L, 9L, "wxpay", 1990, "{}", "{}", "", null);
		long after = Instant.now().getEpochSecond();

		ArgumentCaptor<Long> expireAtCaptor = ArgumentCaptor.forClass(Long.class);
		verify(snapshotService)
				.createPayingSnapshot(
						eq(1L),
						eq(9L),
						eq(OrderCheckoutSnapshotStatus.SCOPE_FRONT),
						eq("wxpay"),
						eq(1990),
						expireAtCaptor.capture(),
						eq("{}"),
						eq("{}"));
		long expireAt = expireAtCaptor.getValue();
		assertTrue(expireAt >= before + 15 * 60L);
		assertTrue(expireAt <= after + 15 * 60L + 1);

		verify(resourceService).occupy(snap);
		verify(snapshotService)
				.voidTimedOutExcept(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, 11L);
		assertEquals(false, out.get("order_created"));
		assertEquals("1001", String.valueOf(out.get("order_id")));
	}

	@Test
	void firstSubmitOmitsCheckoutPayloads() {
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.empty());
		when(validitySettingReadService.getOrderSetting(1L))
				.thenReturn(Map.of("order_cancel_time", 15));
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
		String paramsJson = "{\"pay_type\":\"wxpay\"}";
		String orderDataJson = "{\"total_fee\":1990}";

		Map<String, Object> out =
				service.submitFront(
						1L, 9L, "wxpay", 1990, paramsJson, orderDataJson, "", null);

		assertEquals(false, out.get("order_created"));
		assertEquals("1001", String.valueOf(out.get("order_id")));
		assertFalse(out.containsKey("checkout_params"));
		assertFalse(out.containsKey("checkout_order_data"));
		assertFalse(out.containsKey("snapshot_id"));
	}

	@Test
	void occupyFailureVoidsSnapshotAndDoesNotReturnReservedOrderId() {
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.empty());
		OrderCheckoutSnapshot snap = payingSnap();
		when(snapshotService.createPayingSnapshot(
						anyLong(), anyLong(), any(), any(), anyInt(), anyLong(), any(), any()))
				.thenReturn(snap);
		doThrow(new RuntimeException("商品库存不足")).when(resourceService).occupy(snap);
		assertThrows(
				RuntimeException.class,
				() -> service.submitFront(1L, 9L, "wxpay", 1990, "{}", "{}", "", null));
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.VOIDED);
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