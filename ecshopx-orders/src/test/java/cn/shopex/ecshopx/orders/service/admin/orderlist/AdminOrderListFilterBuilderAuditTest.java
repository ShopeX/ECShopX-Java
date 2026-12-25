package cn.shopex.ecshopx.orders.service.admin.orderlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class AdminOrderListFilterBuilderAuditTest {

	private final AdminOrderListFilterBuilder builder =
			new AdminOrderListFilterBuilder(
					mock(AdminOrderListDistributorSalesmanLookup.class),
					mock(AdminOrderListSupplierOperatorIdsLookup.class));

	@Test
	void waitAuditAlias() {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setParameter("order_status", "waitaudit");
		Map<String, Object> f = builder.build(1L, Map.of("operator_type", "admin"), req).filter();
		assertEquals("PAYED", f.get("order_status"));
		assertEquals("processing", f.get("audit_status"));
		assertEquals("PENDING", f.get("delivery_status"));
	}

	@Test
	void notshipRequiresApproved() {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setParameter("order_status", "notship");
		Map<String, Object> f = builder.build(1L, Map.of("operator_type", "admin"), req).filter();
		assertEquals("approved", f.get("audit_status"));
	}

	@Test
	void zitiRequiresApproved() {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setParameter("order_status", "ziti");
		Map<String, Object> f = builder.build(1L, Map.of("operator_type", "admin"), req).filter();
		assertEquals("approved", f.get("audit_status"));
	}
}