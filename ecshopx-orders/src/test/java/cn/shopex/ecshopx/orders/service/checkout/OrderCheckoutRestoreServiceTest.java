package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
	}
}