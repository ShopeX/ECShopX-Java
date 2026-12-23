package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OrderCheckoutScopeTest {

	@Test
	void switchOffNeverUsesSnapshot() {
		assertFalse(OrderCheckoutScope.usesPayThenCreate(false, "normal", "wxpay", 100));
	}

	@Test
	void zeroFeeCodOfflineMembercardStayCreateFirst() {
		assertFalse(OrderCheckoutScope.usesPayThenCreate(true, "normal", "wxpay", 0));
		assertFalse(OrderCheckoutScope.usesPayThenCreate(true, "normal", "offline_pay", 100));
		assertFalse(OrderCheckoutScope.usesPayThenCreate(true, "membercard", "wxpay", 100));
	}

	@Test
	void timedFrontTypesUseSnapshotWhenSwitchOn() {
		assertTrue(OrderCheckoutScope.usesPayThenCreate(true, "normal", "wxpay", 100));
		assertTrue(OrderCheckoutScope.usesPayThenCreate(true, "normal_seckill", "wxpay", 100));
		assertTrue(OrderCheckoutScope.usesPayThenCreate(true, "normal_pointsmall", "wxpay", 100));
	}
}