package cn.shopex.ecshopx.orders.service.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderResourceLineFactoryTest {

	private static final long COMPANY = 38L;

	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	private OrderResourceLineFactory factory;

	@BeforeEach
	void setUp() {
		factory = new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		lenient().when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of());
	}

	@Test
	void ruleConsumerTrueLogisticsRoutesDual() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		List<OrderResourceLine> lines = factory.fromCreateParams(logisticsParams(10004L, 0L, true));
		assertThat(stockLine(lines).getPoolType()).isEqualTo("DUAL");
		assertThat(stockLine(lines).getDistributorId()).isEqualTo(10004L);
	}

	@Test
	void ruleConsumerFalseLogisticsSupplierRoutesSupplier() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);
		List<OrderResourceLine> lines = factory.fromCreateParams(logisticsParams(10004L, 77L, true));
		assertThat(stockLine(lines).getPoolType()).isEqualTo("SUPPLIER");
	}

	@Test
	void ruleConsumerFalseNonSupplierTotalStoreRoutesPlatform() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);
		List<OrderResourceLine> lines = factory.fromCreateParams(logisticsParams(10004L, 0L, true));
		assertThat(stockLine(lines).getPoolType()).isEqualTo("PLATFORM");
	}

	@Test
	void ruleConsumerFalseNonSupplierStoreStockRoutesDistributor() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);
		List<OrderResourceLine> lines = factory.fromCreateParams(logisticsParams(10004L, 0L, false));
		assertThat(stockLine(lines).getPoolType()).isEqualTo("DISTRIBUTOR");
	}

	@Test
	void zitiRoutesDistributorWhenRuleConsumerEnabled() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		NormalOrderCreateParams p = logisticsParams(10004L, 0L, true);
		p.getOrderData().put("receipt_type", "ziti");
		List<OrderResourceLine> lines = factory.fromCreateParams(p);
		assertThat(stockLine(lines).getPoolType()).isEqualTo("DISTRIBUTOR");
	}

	@Test
	void missingLineDistributorIdDefaultsToZeroLikeMinusStores() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);
		NormalOrderCreateParams p = logisticsParams(10004L, 0L, false);
		@SuppressWarnings("unchecked")
		Map<String, Object> item = ((List<Map<String, Object>>) p.getOrderData().get("items")).get(0);
		item.remove("distributor_id");
		List<OrderResourceLine> lines = factory.fromCreateParams(p);
		assertThat(stockLine(lines).getDistributorId()).isEqualTo(0L);
		assertThat(stockLine(lines).getPoolType()).isEqualTo("PLATFORM");
	}

	@Test
	void employeeShareStoreLogisticsIsNotDualAndMatchesOrchestratorPool() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		NormalOrderCreateParams p = logisticsParams(10004L, 0L, true);
		p.getParams().put("order_type", "normal_employee_purchase");
		p.getOrderData().put("order_class", "employee_purchase");
		p.getOrderData().put("if_share_store", true);
		List<OrderResourceLine> lines = factory.fromCreateParams(p);
		OrderResourceLine line = stockLine(lines);
		assertThat(line.getPoolType()).isNotEqualTo("DUAL");
		assertThat(line.getPoolType()).isEqualTo("PLATFORM");
		assertThat(line.getOrderClass()).isNotEqualTo("employee_purchase");
	}

	@Test
	void employeeShareStoreStoreStockRoutesDistributor() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		NormalOrderCreateParams p = logisticsParams(10004L, 0L, false);
		p.getParams().put("order_type", "normal_employee_purchase");
		p.getOrderData().put("order_class", "employee_purchase");
		p.getOrderData().put("if_share_store", true);
		List<OrderResourceLine> lines = factory.fromCreateParams(p);
		assertThat(stockLine(lines).getPoolType()).isEqualTo("DISTRIBUTOR");
	}

	@Test
	void employeeIndependentPoolKeptWhenShareStoreOff() {
		NormalOrderCreateParams p = logisticsParams(10004L, 0L, true);
		p.getParams().put("order_type", "normal_employee_purchase");
		p.getParams().put("activity_id", 77L);
		p.getOrderData().put("order_class", "employee_purchase");
		p.getOrderData().put("if_share_store", false);
		List<OrderResourceLine> lines = factory.fromCreateParams(p);
		OrderResourceLine line = stockLine(lines);
		assertThat(line.getOrderClass()).isEqualTo("employee_purchase");
		assertThat(line.getSupplierId()).isEqualTo(77L);
	}

	@Test
	void dualSnapshotLineRestoresPersistedStoreSplitIncludingZero() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		NormalOrderCreateParams mixed = logisticsParams(10004L, 0L, true);
		@SuppressWarnings("unchecked")
		Map<String, Object> storePart = ((List<Map<String, Object>>) mixed.getOrderData().get("items")).get(0);
		storePart.put("store_pool_num", 1);
		storePart.put("store_pool_split_persisted", true);

		OrderResourceLine restored = stockLine(factory.fromCreateParams(mixed));
		assertThat(restored.getPoolType()).isEqualTo("DUAL");
		assertThat(restored.getStorePoolNum()).isEqualTo(1);
		assertThat(restored.isStorePoolSplitPersisted()).isTrue();

		NormalOrderCreateParams warehouseOnly = logisticsParams(10004L, 0L, true);
		@SuppressWarnings("unchecked")
		Map<String, Object> warehouseItem =
				((List<Map<String, Object>>) warehouseOnly.getOrderData().get("items")).get(0);
		warehouseItem.put("store_pool_num", 0);
		warehouseItem.put("store_pool_split_persisted", true);

		OrderResourceLine warehouse = stockLine(factory.fromCreateParams(warehouseOnly));
		assertThat(warehouse.getStorePoolNum()).isEqualTo(0);
		assertThat(warehouse.isStorePoolSplitPersisted()).isTrue();
	}

	@Test
	void dualSnapshotLineWithoutPersistedFlagStaysUnpersisted() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		OrderResourceLine dual = stockLine(factory.fromCreateParams(logisticsParams(10004L, 0L, true)));
		assertThat(dual.getPoolType()).isEqualTo("DUAL");
		assertThat(dual.isStorePoolSplitPersisted()).isFalse();
	}

	@Test
	void dualPersistedRemainingQtyUsesRemainingStoreSplitAfterPartialFulfill() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		cn.shopex.ecshopx.orders.domain.NormalOrders order = new cn.shopex.ecshopx.orders.domain.NormalOrders();
		order.setCompanyId(COMPANY);
		order.setOrderId(100L);
		order.setOrderClass("normal");
		order.setReceiptType("logistics");
		order.setDistributorId(10004L);
		cn.shopex.ecshopx.orders.domain.NormalOrdersItems item =
				new cn.shopex.ecshopx.orders.domain.NormalOrdersItems();
		item.setId(11L);
		item.setItemId(100L);
		item.setNum(3);
		item.setDeliveryItemNum(1);
		item.setCancelItemNum(0);
		item.setDistributorId(10004L);
		item.setSupplierId(0);
		item.setIsTotalStore(true);
		item.setStorePoolNum(2);
		item.setOrderItemType("normal");

		List<OrderResourceLine> lines =
				factory.fromPersistedOrder(order, List.of(item), List.of(), false, row -> 2);

		OrderResourceLine dual = stockLine(lines);
		assertThat(dual.getPoolType()).isEqualTo("DUAL");
		assertThat(dual.getQty()).isEqualTo(2);
		assertThat(dual.getStorePoolNum()).isEqualTo(1);
	}

	@Test
	void dualPersistedLineWithMissingSplitIsNotMarkedPersisted() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		cn.shopex.ecshopx.orders.domain.NormalOrders order = new cn.shopex.ecshopx.orders.domain.NormalOrders();
		order.setCompanyId(COMPANY);
		order.setOrderId(100L);
		order.setOrderClass("normal");
		order.setReceiptType("logistics");
		order.setDistributorId(10004L);
		cn.shopex.ecshopx.orders.domain.NormalOrdersItems item =
				new cn.shopex.ecshopx.orders.domain.NormalOrdersItems();
		item.setId(11L);
		item.setItemId(100L);
		item.setNum(2);
		item.setDistributorId(10004L);
		item.setSupplierId(0);
		item.setIsTotalStore(true);
		item.setStorePoolNum(null);
		item.setOrderItemType("normal");

		List<OrderResourceLine> lines =
				factory.fromPersistedOrder(order, List.of(item), List.of(), false, row -> 2);

		OrderResourceLine dual = stockLine(lines);
		assertThat(dual.getPoolType()).isEqualTo("DUAL");
		assertThat(dual.isStorePoolSplitPersisted()).isFalse();
	}

	@Test
	void appendsLimitAndSeckillQuotaLines() {
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);
		NormalOrderCreateParams p = logisticsParams(10004L, 0L, true);
		p.getOrderData().put("order_class", "seckill");
		p.getOrderData().put("seckill_id", 501L);
		@SuppressWarnings("unchecked")
		Map<String, Object> item = ((List<Map<String, Object>>) p.getOrderData().get("items")).get(0);
		item.put("activity_price", 199);
		Map<String, Object> limited = new LinkedHashMap<>();
		limited.put("activity_type", "limited_buy");
		limited.put("item_id", 100L);
		limited.put("activity_id", 88L);
		limited.put("shop_id", 10004L);
		Map<String, Object> sale = new LinkedHashMap<>();
		sale.put("activity_type", "limited_time_sale");
		sale.put("item_id", 100L);
		sale.put("activity_id", 501L);
		p.getOrderData().put("items_promotion", List.of(limited, sale));

		List<OrderResourceLine> lines = factory.fromCreateParams(p);
		assertThat(lines).extracting(OrderResourceLine::getPoolType)
				.contains("SECKILL", "LIMIT", "SECKILL_QUOTA");
		OrderResourceLine limit = lines.stream().filter(l -> "LIMIT".equals(l.getPoolType())).findFirst().orElseThrow();
		assertThat(limit.getSupplierId()).isEqualTo(88L);
		OrderResourceLine quota =
				lines.stream().filter(l -> "SECKILL_QUOTA".equals(l.getPoolType())).findFirst().orElseThrow();
		assertThat(quota.getSupplierId()).isEqualTo(501L);
		assertThat(quota.getStorePoolNum()).isEqualTo(199 * 2);
	}

	private static NormalOrderCreateParams logisticsParams(long distributorId, long supplierId, boolean totalStore) {
		Map<String, Object> item = new LinkedHashMap<>();
		item.put("item_id", 100L);
		item.put("num", 2);
		item.put("distributor_id", distributorId);
		item.put("supplier_id", supplierId);
		item.put("is_total_store", totalStore);

		Map<String, Object> od = new LinkedHashMap<>();
		od.put("company_id", COMPANY);
		od.put("order_id", 100L);
		od.put("receipt_type", "logistics");
		od.put("order_class", "normal");
		od.put("distributor_id", distributorId);
		od.put("items", List.of(item));

		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.setOrderData(od);
		p.getOrdersInsertResult().put("company_id", COMPANY);
		p.getOrdersInsertResult().put("order_id", 100L);
		return p;
	}

	private static OrderResourceLine stockLine(List<OrderResourceLine> lines) {
		return lines.stream()
				.filter(l -> !"LIMIT".equals(l.getPoolType()) && !"SECKILL_QUOTA".equals(l.getPoolType()))
				.findFirst()
				.orElseThrow();
	}
}
