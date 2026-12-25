package cn.shopex.ecshopx.orders.service.audit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import org.junit.jupiter.api.Test;

class OrderAuditShipGuardTest {

	@Test
	void processingPayedOrderBlocked() {
		NormalOrders order = new NormalOrders();
		order.setOrderStatus("PAYED");
		order.setAuditStatus("processing");
		ResourceException ex =
				assertThrows(ResourceException.class, () -> OrderAuditShipGuard.assertApprovedForShip(order));
		assertEquals("订单未审核通过，不能发货", ex.getMessage());
	}

	@Test
	void approvedPayedOrderAllowed() {
		NormalOrders order = new NormalOrders();
		order.setOrderStatus("PAYED");
		order.setAuditStatus("approved");
		assertDoesNotThrow(() -> OrderAuditShipGuard.assertApprovedForShip(order));
	}

	@Test
	void unpaidNotCheckedHere() {
		NormalOrders order = new NormalOrders();
		order.setOrderStatus("NOTPAY");
		order.setAuditStatus("processing");
		assertDoesNotThrow(() -> OrderAuditShipGuard.assertApprovedForShip(order));
	}
}