package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import static org.mockito.Mockito.lenient;
import cn.shopex.ecshopx.goods.service.items.ItemAvailableStoreResolver;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemStoreService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CheckoutCartLogisticsSupplierStoreClampServiceTest {

	@Mock
	private SupplierItemStoreService supplierItemStoreService;
	@Mock OnlineRuleInventoryService onlineRuleInventoryService;
	@Mock ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	@Mock PresaleCartSellableSupport presaleCartSellableSupport;

	private CheckoutCartLogisticsSupplierStoreClampService service;

	@BeforeEach
	void setUp() {
		org.mockito.Mockito.lenient()
				.when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(org.mockito.ArgumentMatchers.anyLong()))
				.thenReturn(true);
		lenient()
				.when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(org.mockito.ArgumentMatchers.anyLong()))
				.thenReturn(true);
		lenient()
				.when(presaleCartSellableSupport.activePresaleSellableByItemId(
						org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any()))
				.thenReturn(Map.of());
		service = new CheckoutCartLogisticsSupplierStoreClampService(
				new ItemAvailableStoreResolver(supplierItemStoreService, itemsCategoryDistributorIdResolver, onlineRuleInventoryService),
				onlineRuleInventoryService,
				itemsCategoryDistributorIdResolver,
				presaleCartSellableSupport);
	}

	@Test
	void checkout_presaleLineFlag_usesPresaleStockOnCtx() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 10625L);
		line.put("item_name", "预售品");
		line.put("num", 2);
		line.put("is_presale", Boolean.TRUE);
		line.put("presale_stock", 2);
		line.put("store", 1);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, Map.of("receipt_type", "logistics"), valid, new ArrayList<>(), Map.of());

		assertTrue(tips.isEmpty());
		assertEquals(2, line.get("num"));
	}

	@Test
	void checkout_presale_usesPresaleStock_ignoresMergedSellable() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 10625L);
		line.put("item_name", "预售品");
		line.put("num", 2);
		line.put("distributor_id", 129L);
		line.put("store", 0);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		when(presaleCartSellableSupport.activePresaleSellableByItemId(eq(38L), org.mockito.ArgumentMatchers.any()))
				.thenReturn(Map.of(10625L, 2));

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, Map.of("receipt_type", "logistics"), valid, new ArrayList<>(), Map.of());

		assertTrue(tips.isEmpty());
		assertEquals(2, line.get("num"));
	}

	@Test
	void logistics_selfOperated_standard_clampsByMergedSellable() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 200L);
		line.put("item_name", "自营商品");
		line.put("num", 5);
		line.put("distributor_id", 11L);
		line.put("store", 99);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(141L, 11L, 200L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedSellable(src, 141L, 11L, 200L)).thenReturn(2);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "logistics"), valid, new ArrayList<>(), Map.of());

		assertEquals(1, tips.size());
		assertEquals(5, tips.get(0).get("original_num"));
		assertEquals(2, tips.get(0).get("available_num"));
		assertEquals(2, line.get("num"));
		assertEquals(99, line.get("store"));
	}

	@Test
	void logisticsClamp_returnsAdjustmentAndKeepsCartNum() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 100L);
		line.put("item_name", "测试商品");
		line.put("num", 5);
		line.put("supplier_id", 9L);
		line.put("supplier_item_id", 88L);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		Map<String, Object> sku = new HashMap<>(line);
		Map<Long, Map<String, Object>> skuByItem = Map.of(100L, sku);
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(141L)).thenReturn(false);
		when(supplierItemStoreService.resolveSupplierItemStore(141L, 88L)).thenReturn(2);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "logistics"), valid, new ArrayList<>(), skuByItem);

		assertEquals(1, tips.size());
		assertEquals(5, tips.get(0).get("original_num"));
		assertEquals(2, tips.get(0).get("available_num"));
		assertEquals(2, line.get("num"));
		assertEquals(5, line.get("cart_num"));
	}

	@Test
	void noClamp_returnsEmpty() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 100L);
		line.put("num", 1);
		line.put("distributor_id", 11L);
		line.put("store", 10);
		line.put("logistics_store", 0);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);

		// 自提：仅门店池可售且充足 → 不触发 clamp
		when(onlineRuleInventoryService.storePoolSellable(141L, 11L, 100L)).thenReturn(10);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "ziti"), valid, new ArrayList<>(), Map.of());

		assertTrue(tips.isEmpty());
		assertEquals(1, line.get("num"));
	}

	@Test
	void ziti_storeNotEnabled_clampsToZeroWithTip() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 100L);
		line.put("item_name", "「outdoor jacket」风云御者防风防水冲锋衣");
		line.put("num", 1);
		line.put("distributor_id", 11L);
		line.put("store", 99);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		List<Map<String, Object>> invalid = new ArrayList<>();
		when(onlineRuleInventoryService.storePoolSellable(141L, 11L, 100L)).thenReturn(0);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "ziti"), valid, invalid, Map.of());

		assertTrue(valid.isEmpty());
		assertEquals(1, invalid.size());
		assertEquals(1, tips.size());
		assertEquals(0, tips.get(0).get("available_num"));
		String tip = CheckoutCartLogisticsSupplierStoreClampService.buildStoreQuantityAdjustTip(
				tips, false, "");
		assertTrue(tip.contains("当前配送方式下部分商品库存不足"));
		assertTrue(tip.contains("暂无库存"));
	}

	@Test
	void merchant_storeInsufficient_clampsNumWithTip() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 100L);
		line.put("item_name", "测试商品");
		line.put("num", 5);
		line.put("distributor_id", 11L);
		line.put("store", 99);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		when(onlineRuleInventoryService.storePoolSellable(141L, 11L, 100L)).thenReturn(2);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "merchant"), valid, new ArrayList<>(), Map.of());

		assertEquals(1, tips.size());
		assertEquals(5, tips.get(0).get("original_num"));
		assertEquals(2, tips.get(0).get("available_num"));
		assertEquals(2, line.get("num"));
	}

	@Test
	void logisticsClampToZero_removesLineAndRecordsAdjustment() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 100L);
		line.put("item_name", "测试");
		line.put("num", 1);
		line.put("is_checked", true);
		line.put("supplier_id", 9L);
		line.put("supplier_item_id", 88L);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		List<Map<String, Object>> invalid = new ArrayList<>();
		Map<String, Object> sku = new HashMap<>(line);
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(141L)).thenReturn(false);
		when(supplierItemStoreService.resolveSupplierItemStore(141L, 88L)).thenReturn(0);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "logistics"), valid, invalid, Map.of(100L, sku));

		assertTrue(valid.isEmpty());
		assertEquals(1, invalid.size());
		assertEquals(1, tips.size());
		assertEquals(0, tips.get(0).get("available_num"));
		String tip = CheckoutCartLogisticsSupplierStoreClampService.buildStoreQuantityAdjustTip(
				tips, true, "ziti");
		assertTrue(tip.contains("切换为自提"));
	}

	@Test
	void logisticsClampUnchecked_silentlyRemovesWithoutAdjustmentTip() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 7894L);
		line.put("item_name", "测试");
		line.put("num", 1);
		line.put("is_checked", false);
		line.put("supplier_id", 657L);
		line.put("supplier_item_id", 344L);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		List<Map<String, Object>> invalid = new ArrayList<>();
		Map<String, Object> sku = new HashMap<>(line);
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(141L)).thenReturn(false);
		when(supplierItemStoreService.resolveSupplierItemStore(141L, 344L)).thenReturn(0);

		List<Map<String, Object>> tips = service.clampIfNeeded(
				141L, true, Map.of("receipt_type", "logistics"), valid, invalid, Map.of(7894L, sku));

		assertTrue(valid.isEmpty());
		assertEquals(1, invalid.size());
		assertTrue(tips.isEmpty());
	}
	@Test
	void standardSupplierLogisticsUsesRuleAndPickupUsesShopPool() {
		Map<String, Object> line = new HashMap<>(Map.of(
				"item_id", 100L, "supplier_id", 9L, "supplier_item_id", 88L,
				"shop_id", 11L, "num", 5, "store", 99));
		EffectiveSource source = new EffectiveSource(true, true, false, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(141L, 11L, 100L)).thenReturn(source);
		when(onlineRuleInventoryService.mergedSellable(source, 141L, 11L, 100L)).thenReturn(4);
		service.clampIfNeeded(141L, true, Map.of("receipt_type", "logistics"),
				new ArrayList<>(List.of(line)), new ArrayList<>(), Map.of());
		assertEquals(4, line.get("num"));
		line.put("num", 4);
		when(onlineRuleInventoryService.storePoolSellable(141L, 11L, 100L)).thenReturn(2);
		service.clampIfNeeded(141L, true, Map.of("receipt_type", "ziti"),
				new ArrayList<>(List.of(line)), new ArrayList<>(), Map.of());
		assertEquals(2, line.get("num"));
		org.mockito.Mockito.verifyNoInteractions(supplierItemStoreService);
	}

	@Test
	void logistics_addsBackOwnPayingOccupyWhenPublicSellableIsZero() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 6773L);
		line.put("item_name", "冲锋衣");
		line.put("num", 1);
		line.put("distributor_id", 129L);
		line.put("store", 9);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 6773L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedSellable(src, 38L, 129L, 6773L)).thenReturn(0);
		Map<String, Object> occupy = new HashMap<>();
		occupy.put("item_id", 6773L);
		occupy.put("num", 1);
		occupy.put("store_pool_num", 1);
		occupy.put("store_pool_split_persisted", true);
		Map<String, Object> input = new HashMap<>();
		input.put("receipt_type", "logistics");
		input.put("checkout_occupy_fingerprint", "6773x1");
		input.put("checkout_occupy_items", List.of(occupy));

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, input, valid, new ArrayList<>(), Map.of());

		assertTrue(tips.isEmpty());
		assertEquals(1, line.get("num"));
		assertEquals(1, valid.size());
	}

	@Test
	void logistics_ownOccupyDoesNotCoverExtraCartQty() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 6773L);
		line.put("item_name", "冲锋衣");
		line.put("num", 2);
		line.put("distributor_id", 129L);
		line.put("store", 9);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 6773L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedSellable(src, 38L, 129L, 6773L)).thenReturn(0);
		Map<String, Object> occupy = new HashMap<>();
		occupy.put("item_id", 6773L);
		occupy.put("num", 1);
		occupy.put("store_pool_num", 1);
		occupy.put("store_pool_split_persisted", true);
		Map<String, Object> input = new HashMap<>();
		input.put("receipt_type", "logistics");
		input.put("checkout_occupy_fingerprint", "6773x1");
		input.put("checkout_occupy_items", List.of(occupy));

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, input, valid, new ArrayList<>(), Map.of());

		assertEquals(1, tips.size());
		assertEquals(1, tips.get(0).get("available_num"));
		assertEquals(1, line.get("num"));
	}

	@Test
	void logistics_changedGoodsDoesNotAddBackOwnOccupy() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 6773L);
		line.put("item_name", "冲锋衣");
		line.put("num", 1);
		line.put("distributor_id", 129L);
		line.put("store", 9);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		List<Map<String, Object>> invalid = new ArrayList<>();
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 6773L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedSellable(src, 38L, 129L, 6773L)).thenReturn(0);
		Map<String, Object> occupy = new HashMap<>();
		occupy.put("item_id", 100L);
		occupy.put("num", 1);
		Map<String, Object> input = new HashMap<>();
		input.put("receipt_type", "logistics");
		input.put("checkout_occupy_fingerprint", "100x1");
		input.put("checkout_occupy_items", List.of(occupy));

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, input, valid, invalid, Map.of());

		assertEquals(1, tips.size());
		assertEquals(0, tips.get(0).get("available_num"));
		assertTrue(valid.isEmpty());
	}

	@Test
	void ziti_addsBackOnlyPersistedStorePoolOccupy() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 6773L);
		line.put("item_name", "冲锋衣");
		line.put("num", 1);
		line.put("distributor_id", 129L);
		line.put("store", 9);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		when(onlineRuleInventoryService.storePoolSellable(38L, 129L, 6773L)).thenReturn(0);
		Map<String, Object> occupy = new HashMap<>();
		occupy.put("item_id", 6773L);
		occupy.put("num", 1);
		occupy.put("store_pool_num", 0);
		occupy.put("store_pool_split_persisted", true);
		Map<String, Object> input = new HashMap<>();
		input.put("receipt_type", "ziti");
		input.put("checkout_occupy_fingerprint", "6773x1");
		input.put("checkout_occupy_items", List.of(occupy));
		List<Map<String, Object>> invalid = new ArrayList<>();

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, input, valid, invalid, Map.of());

		assertEquals(1, tips.size());
		assertEquals(0, tips.get(0).get("available_num"));
		assertTrue(valid.isEmpty());
	}

	@Test
	void ziti_addsBackPersistedStorePoolOccupyWhenPublicSellableIsZero() {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 6773L);
		line.put("item_name", "冲锋衣");
		line.put("num", 1);
		line.put("distributor_id", 129L);
		line.put("store", 9);
		line.put("is_checked", true);
		List<Map<String, Object>> valid = new ArrayList<>();
		valid.add(line);
		when(onlineRuleInventoryService.storePoolSellable(38L, 129L, 6773L)).thenReturn(0);
		Map<String, Object> occupy = new HashMap<>();
		occupy.put("item_id", 6773L);
		occupy.put("num", 1);
		occupy.put("store_pool_num", 1);
		occupy.put("store_pool_split_persisted", true);
		Map<String, Object> input = new HashMap<>();
		input.put("receipt_type", "ziti");
		input.put("checkout_occupy_fingerprint", "6773x1");
		input.put("checkout_occupy_items", List.of(occupy));

		List<Map<String, Object>> tips = service.clampIfNeeded(
				38L, true, input, valid, new ArrayList<>(), Map.of());

		assertTrue(tips.isEmpty());
		assertEquals(1, line.get("num"));
		assertEquals(1, valid.size());
	}

}
