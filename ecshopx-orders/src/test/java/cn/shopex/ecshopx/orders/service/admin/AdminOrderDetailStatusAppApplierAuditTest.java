package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import cn.shopex.ecshopx.orders.service.presale.OrderPresaleRefundDepositButtonSupport;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdminOrderDetailStatusAppApplierAuditTest {

	private final AdminOrderDetailStatusAppApplier applier =
			new AdminOrderDetailStatusAppApplier(mock(OrderPresaleRefundDepositButtonSupport.class));

	@Test
	void adminShowsWaitAudit() {
		Map<String, Object> order = payedProcessing();
		applier.apply(order, Map.of(), "", "api");
		assertEquals("待审核", order.get("order_status_msg"));
		assertEquals("PAYED_WAIT_AUDIT", order.get("order_status_des"));
	}

	@Test
	void frontStillShowsWaitShip() {
		Map<String, Object> order = payedProcessing();
		applier.apply(order, Map.of(), "", "front_detail");
		assertEquals("待发货", order.get("order_status_msg"));
	}

	private static Map<String, Object> payedProcessing() {
		Map<String, Object> order = new HashMap<>();
		order.put("order_status", "PAYED");
		order.put("audit_status", "processing");
		order.put("cancel_status", "NO_APPLY_CANCEL");
		order.put("delivery_status", "PENDING");
		order.put("ziti_status", "NOTZITI");
		order.put("receipt_type", "logistics");
		return order;
	}
}