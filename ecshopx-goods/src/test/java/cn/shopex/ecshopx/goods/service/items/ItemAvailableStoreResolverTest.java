package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemAvailableStoreResolverTest {

	@Mock
	private SupplierItemStoreService supplierItemStoreService;
	@Mock
	private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	@Mock
	private OnlineRuleInventoryService onlineRuleInventoryService;

	private ItemAvailableStoreResolver resolver;

	@BeforeEach
	void setUp() {
		org.mockito.Mockito.lenient()
				.when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(org.mockito.ArgumentMatchers.anyLong()))
				.thenReturn(false);
		resolver = new ItemAvailableStoreResolver(supplierItemStoreService, itemsCategoryDistributorIdResolver, onlineRuleInventoryService);
	}

	@Test
	void standardRuleConsumer_ignoresTotalStoreFlag_usesStoreOnly() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(4L)).thenReturn(true);
		Map<String, Object> ctx = ctx(0L, 0L, 18, 6, true);
		assertEquals(18, resolver.resolveAvailable(4L, "ziti", ctx));
	}

	@Test
	void logisticsSupplier_usesSupplierItemStore() {
		when(supplierItemStoreService.resolveSupplierItemStore(1L, 88L)).thenReturn(7);
		Map<String, Object> ctx = ctx(9L, 88L, 100, 50, true);

		assertEquals(7, resolver.resolveAvailable(1L, "logistics", ctx));
	}

	@Test
	void logisticsSupplier_missingSupplierItemId_fallsBackToLogisticsStore() {
		Map<String, Object> ctx = ctx(9L, 0L, 100, 12, true);

		assertEquals(12, resolver.resolveAvailable(1L, "logistics", ctx));
	}

	@Test
	void logisticsNonSupplier_usesStore() {
		Map<String, Object> ctx = ctx(0L, 0L, 33, 10, true);

		assertEquals(33, resolver.resolveAvailable(1L, "logistics", ctx));
	}

	@Test
	void nonLogistics_isTotalStoreFalse_usesStore() {
		Map<String, Object> ctx = ctx(9L, 88L, 15, 8, false);

		assertEquals(15, resolver.resolveAvailable(1L, "ziti", ctx));
	}

	@Test
	void nonLogistics_localStorePreferStoreMinusLogistics() {
		Map<String, Object> ctx = ctx(9L, 88L, 20, 8, true);

		assertEquals(12, resolver.resolveAvailable(1L, "ziti", ctx));
	}

	@Test
	void nonLogistics_negativeLocal_fallsBackToStore() {
		Map<String, Object> ctx = ctx(9L, 88L, 5, 10, true);

		assertEquals(5, resolver.resolveAvailable(1L, "merchant", ctx));
	}

	@Test
	void cartDisplay_takesMaxOfLogisticsAndLocal() {
		when(supplierItemStoreService.resolveSupplierItemStore(1L, 88L)).thenReturn(7);
		Map<String, Object> ctx = ctx(9L, 88L, 20, 8, true);

		// logistics=7 (supplier), local=12 (20-8) → max=12
		assertEquals(12, resolver.resolveAvailableForCartDisplay(1L, ctx));
	}

	@Test
	void cartDisplay_zeroWhenBothPathsEmpty() {
		when(supplierItemStoreService.resolveSupplierItemStore(1L, 88L)).thenReturn(0);
		Map<String, Object> ctx = ctx(9L, 88L, 0, 0, true);

		assertEquals(0, resolver.resolveAvailableForCartDisplay(1L, ctx));
	}

	private static Map<String, Object> ctx(
			long supplierId, long supplierItemId, int store, int logisticsStore, boolean totalStore) {
		Map<String, Object> m = new HashMap<>();
		m.put("supplier_id", supplierId);
		m.put("supplier_item_id", supplierItemId);
		m.put("store", store);
		m.put("logistics_store", logisticsStore);
		m.put("is_total_store", totalStore);
		return m;
	}
	@Test
	void standardSupplierLogisticsUsesMergedRuleStock() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(4L)).thenReturn(true);
		Map<String, Object> ctx = ctx(9L, 88L, 99, 50, true);
		ctx.put("item_id", 100L);
		ctx.put("shop_id", 11L);
		var source = new cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource(true, true, true, "global");
		when(onlineRuleInventoryService.effectiveSource(4L, 11L, 100L)).thenReturn(source);
		when(onlineRuleInventoryService.mergedSellable(source, 4L, 11L, 100L)).thenReturn(8);
		assertEquals(8, resolver.resolveAvailable(4L, "logistics", ctx));
		org.mockito.Mockito.verifyNoInteractions(supplierItemStoreService);
	}

	@Test
	void standardSupplierPickupAndMerchantUseShopRegardlessOfOnlineRule() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(4L)).thenReturn(true);
		Map<String, Object> ctx = ctx(9L, 88L, 99, 50, true);
		ctx.put("item_id", 100L);
		ctx.put("distributor_id", 11L);
		when(onlineRuleInventoryService.storePoolSellable(4L, 11L, 100L)).thenReturn(3);
		assertEquals(3, resolver.resolveAvailable(4L, "ziti", ctx));
		assertEquals(3, resolver.resolveAvailable(4L, "merchant", ctx));
		org.mockito.Mockito.verify(onlineRuleInventoryService, org.mockito.Mockito.never())
				.effectiveSource(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyLong());
	}

	@Test
	void checkoutOwnOccupy_addsBackLogisticsQtyWhenStampedOnLine() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		Map<String, Object> ctx = ctx(0L, 0L, 9, 0, true);
		ctx.put("item_id", 6773L);
		ctx.put("distributor_id", 129L);
		ctx.put("checkout_own_occupy_num", 1);
		ctx.put("checkout_own_store_pool_num", 1);
		ctx.put("checkout_own_store_split_persisted", true);
		var source = new cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource(true, true, true, "global");
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 6773L)).thenReturn(source);
		when(onlineRuleInventoryService.mergedSellable(source, 38L, 129L, 6773L)).thenReturn(0);

		assertEquals(1, resolver.resolveAvailable(38L, "logistics", ctx));
		assertEquals(1, resolver.resolveAvailableForCartDisplay(38L, ctx));
	}

	@Test
	void checkoutOwnOccupy_addsBackPersistedStorePoolForZiti() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		Map<String, Object> ctx = ctx(0L, 0L, 9, 0, true);
		ctx.put("item_id", 6773L);
		ctx.put("distributor_id", 129L);
		ctx.put("checkout_own_occupy_num", 1);
		ctx.put("checkout_own_store_pool_num", 1);
		ctx.put("checkout_own_store_split_persisted", true);
		when(onlineRuleInventoryService.storePoolSellable(38L, 129L, 6773L)).thenReturn(0);

		assertEquals(1, resolver.resolveAvailable(38L, "ziti", ctx));
	}

	@Test
	void checkoutOwnOccupy_zitiDoesNotAddWarehouseOnlyOccupy() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		Map<String, Object> ctx = ctx(0L, 0L, 9, 0, true);
		ctx.put("item_id", 6773L);
		ctx.put("distributor_id", 129L);
		ctx.put("checkout_own_occupy_num", 1);
		ctx.put("checkout_own_store_pool_num", 0);
		ctx.put("checkout_own_store_split_persisted", true);
		when(onlineRuleInventoryService.storePoolSellable(38L, 129L, 6773L)).thenReturn(0);

		assertEquals(0, resolver.resolveAvailable(38L, "ziti", ctx));
	}

}
