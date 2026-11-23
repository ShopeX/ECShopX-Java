package cn.shopex.ecshopx.orders.service.admin.orderlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * ECX-11173：后管普通单列表用 order_class 别名筛预售（落库仍是 is_presale，非 order_class=presale）。
 *
 * <ul>
 *   <li>{@code order_type=normal&order_class=presale} → 仅预售
 *   <li>{@code order_type=normal&order_class=normal} → 排除预售
 * </ul>
 */
class AdminOrderListPresaleClassAliasTest {

	private final AdminOrderListFilterBuilder builder =
			new AdminOrderListFilterBuilder(
					mock(AdminOrderListDistributorSalesmanLookup.class),
					mock(AdminOrderListSupplierOperatorIdsLookup.class));

	private final AdminOrderListTypeRegistry registry = new AdminOrderListTypeRegistry();

	@Test
	void orderClassPresale_mapsToIsPresaleOne_andDispatchesAsNormal() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setParameter("order_type", "normal");
		request.setParameter("order_class", "presale");

		Map<String, Object> filter = builder.build(38L, Map.of("operator_type", "admin"), request).filter();
		assertEquals("1", filter.get("is_presale"));

		String orderClassForRegistry =
				AdminOrderListPresaleClassAlias.orderClassForRegistry("presale");
		assertEquals("", orderClassForRegistry);

		Map<String, Object> mutable = new java.util.LinkedHashMap<>(filter);
		Optional<AdminOrderListExecutorKind> kind =
				registry.resolveOrderListDispatch("normal", orderClassForRegistry, mutable);
		assertTrue(kind.isPresent());
		assertEquals(AdminOrderListExecutorKind.NORMAL, kind.get());
		assertFalse(mutable.containsKey("order_class"));
		assertEquals("1", mutable.get("is_presale"));
	}

	@Test
	void orderClassNormal_mapsToIsPresaleZero_excludingPresale() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setParameter("order_type", "normal");
		request.setParameter("order_class", "normal");

		Map<String, Object> filter = builder.build(38L, Map.of("operator_type", "admin"), request).filter();
		assertEquals("0", filter.get("is_presale"));

		Map<String, Object> mutable = new java.util.LinkedHashMap<>(filter);
		Optional<AdminOrderListExecutorKind> kind =
				registry.resolveOrderListDispatch("normal", "normal", mutable);
		assertTrue(kind.isPresent());
		assertEquals(AdminOrderListExecutorKind.NORMAL, kind.get());
		assertEquals("0", mutable.get("is_presale"));
	}

	@Test
	void orderTypeNormal_withoutOrderClass_doesNotConstrainPresale() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setParameter("order_type", "normal");

		Map<String, Object> filter = builder.build(38L, Map.of("operator_type", "admin"), request).filter();
		assertFalse(filter.containsKey("is_presale"));
	}

	@Test
	void otherOrderClass_doesNotSetIsPresale() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setParameter("order_type", "normal");
		request.setParameter("order_class", "seckill");

		Map<String, Object> filter = builder.build(38L, Map.of("operator_type", "admin"), request).filter();
		assertFalse(filter.containsKey("is_presale"));
	}
}
