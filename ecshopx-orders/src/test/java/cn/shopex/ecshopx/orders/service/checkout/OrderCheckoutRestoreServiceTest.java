package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutRestoreServiceTest {

	@Mock private OrderCheckoutSnapshotService snapshotService;

	private OrderCheckoutRestoreService restoreService;

	@BeforeEach
	void setUp() {
		restoreService = new OrderCheckoutRestoreService(snapshotService, new ObjectMapper());
	}

	@Test
	void sameGoodsRestoresSnapshot() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setOrderDataJson("{\"items\":[{\"item_id\":1,\"num\":1}]}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> restored =
				restoreService.restoreFrontCheckout(
						1L, 9L, Map.of("items", List.of(Map.of("item_id", 1, "num", 1))));
		assertEquals(true, restored.get("restore_snapshot"));
		assertFalse(restored.containsKey("snapshot_id"));
	}

	@Test
	void emptyGoodsFingerprintsDoNotRestoreSnapshot() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setOrderDataJson("{}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> restored =
				restoreService.restoreFrontCheckout(1L, 9L, Map.of("total_fee", 100));
		assertEquals(false, restored.get("restore_snapshot"));
		assertEquals(true, restored.get("keep_old_snapshot"));
		assertFalse(restored.containsKey("snapshot_id"));
	}

	@Test
	void payingSnapshotExposesReservedOrderIdAsCheckoutCouponLock() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setReservedOrderId(1001L);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> params = new java.util.LinkedHashMap<>();
		restoreService.attachActiveFrontCouponLock(1L, 9L, params);
		assertEquals(1001L, params.get("checkout_lock_order_id"));
	}

	@Test
	void payingSnapshotExposesOwnOccupyLinesAndGoodsFingerprint() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setReservedOrderId(1001L);
		snap.setOrderDataJson(
				"{\"items\":[{\"item_id\":6773,\"num\":1,\"store_pool_num\":1,\"store_pool_split_persisted\":true}]}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> params = new java.util.LinkedHashMap<>();
		restoreService.attachActiveFrontCouponLock(1L, 9L, params);
		assertEquals("6773x1", params.get("checkout_occupy_fingerprint"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> occupy = (List<Map<String, Object>>) params.get("checkout_occupy_items");
		assertEquals(1, occupy.size());
		assertEquals(6773L, ((Number) occupy.get(0).get("item_id")).longValue());
		assertEquals(1, ((Number) occupy.get(0).get("num")).intValue());
		assertEquals(1, ((Number) occupy.get(0).get("store_pool_num")).intValue());
	}

	@Test
	void paidWaitOrderDoesNotExposeOwnOccupy() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
		snap.setReservedOrderId(1001L);
		snap.setOrderDataJson("{\"items\":[{\"item_id\":6773,\"num\":1,\"store_pool_num\":1}]}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> params = new java.util.LinkedHashMap<>();
		restoreService.attachActiveFrontCouponLock(1L, 9L, params);
		assertFalse(params.containsKey("checkout_occupy_items"));
		assertFalse(params.containsKey("checkout_occupy_fingerprint"));
		assertFalse(params.containsKey("checkout_lock_order_id"));
	}

	@Test
	void payFailedRetryableDoesNotExposeOwnOccupy() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		snap.setReservedOrderId(1001L);
		snap.setOrderDataJson("{\"items\":[{\"item_id\":6773,\"num\":1}]}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> params = new java.util.LinkedHashMap<>();
		restoreService.attachActiveFrontCouponLock(1L, 9L, params);
		assertFalse(params.containsKey("checkout_occupy_items"));
	}

	@Test
	void changedGoodsKeepsOldSnapshotButShowsCurrentCart() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setOrderDataJson("{\"items\":[{\"item_id\":1,\"num\":1}]}");
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(snap));
		Map<String, Object> restored =
				restoreService.restoreFrontCheckout(
						1L, 9L, Map.of("items", List.of(Map.of("item_id", 2, "num", 1))));
		assertEquals(false, restored.get("restore_snapshot"));
		assertEquals(true, restored.get("keep_old_snapshot"));
		assertFalse(restored.containsKey("snapshot_id"));
	}
}