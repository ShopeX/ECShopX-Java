package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class OrderCheckoutSnapshotStatusTest {

	@Test
	void payingSnapshotStillOccupiesResources() {
		assertTrue(OrderCheckoutSnapshotStatus.occupiesResources(OrderCheckoutSnapshotStatus.PAYING));
		assertTrue(OrderCheckoutSnapshotStatus.occupiesResources(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER));
	}

	@Test
	void timedOutSnapshotKeepsRowButDoesNotOccupy() {
		assertEquals("TIMED_OUT", OrderCheckoutSnapshotStatus.TIMED_OUT);
		assertTrue(OrderCheckoutSnapshotStatus.keepsRowForLatePay(OrderCheckoutSnapshotStatus.TIMED_OUT));
	}
}