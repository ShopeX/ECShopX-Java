package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.distributor.DistributorItemSkuInfoForStoreService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CheckoutCartDistributorStoreOverlayServiceTest {

	@Mock
	private DistributorItemSkuInfoForStoreService distributorItemSkuInfoForStoreService;
	@Mock
	private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	@Mock
	private OnlineRuleInventoryService onlineRuleInventoryService;

	private CheckoutCartDistributorStoreOverlayService service;

	@BeforeEach
	void setUp() {
		org.mockito.Mockito.lenient()
				.when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L))
				.thenReturn(true);
		org.mockito.Mockito.lenient()
				.when(itemsCategoryDistributorIdResolver.isBbcPlatformMenuType(88L))
				.thenReturn(true);
		service =
				new CheckoutCartDistributorStoreOverlayService(
						distributorItemSkuInfoForStoreService,
						itemsCategoryDistributorIdResolver,
						onlineRuleInventoryService);
	}

	@Test
	void applyForLines_presale_skipsMergedStoreOverlay_keepsPresaleStock() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(true);
		di.setStore(1L);
		di.setPrice(300L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 10625L, 129L)).thenReturn(di);

		Map<String, Object> line = new LinkedHashMap<>();
		line.put("item_id", 10625L);
		line.put("shop_id", 129L);
		line.put("is_presale", Boolean.TRUE);
		line.put("store", 2);
		line.put("logistics_store", 2);
		line.put("approve_status", "onsale");

		service.applyForLines(38L, "distributor", List.of(line), Map.of());

		assertEquals(2, line.get("store"));
		assertEquals(2, line.get("logistics_store"));
		assertEquals(300, line.get("price"));
	}

	@Test
	void applyForSkuMaps_independentStore_overlaysShopStockAndFlags() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(false);
		di.setStore(901L);
		di.setPrice(100L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 8116L, 129L)).thenReturn(di);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 8116L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedBook(src, 38L, 129L, 8116L)).thenReturn(12);

		Map<String, Object> gift = new LinkedHashMap<>();
		gift.put("item_id", 8116L);
		gift.put("store", 0);
		gift.put("approve_status", "onsale");
		List<Map<String, Object>> maps = new ArrayList<>();
		maps.add(gift);

		service.applyForSkuMaps(38L, 129L, maps);

		assertFalse(gift.containsKey("is_total_store"));
		assertEquals(0, gift.get("logistics_store"));
		assertEquals(12, gift.get("store"));
	}

	@Test
	void applyForSkuMaps_ruleConsumer_writesMergedFrozen() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(false);
		di.setStore(10L);
		di.setStoreFrozen(1L);
		di.setPrice(100L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 6773L, 129L)).thenReturn(di);
		EffectiveSource src = new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 6773L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedBook(src, 38L, 129L, 6773L)).thenReturn(10);
		when(onlineRuleInventoryService.mergedFrozen(src, 38L, 129L, 6773L)).thenReturn(1);

		Map<String, Object> gift = new LinkedHashMap<>();
		gift.put("item_id", 6773L);
		gift.put("store", 1105);
		gift.put("store_frozen", 0);
		gift.put("approve_status", "onsale");

		service.applyForSkuMaps(38L, 129L, List.of(gift));

		assertEquals(10, gift.get("store"));
		assertEquals(1, gift.get("store_frozen"));
	}

	@Test
	void applyForSkuMaps_totalStore_keepsPlatformStock_overlaysShopPrice() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(true);
		di.setStore(5L);
		di.setPrice(19900L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 8116L, 129L)).thenReturn(di);
		EffectiveSource src = new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 8116L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedBook(src, 38L, 129L, 8116L)).thenReturn(20);

		Map<String, Object> gift = new LinkedHashMap<>();
		gift.put("item_id", 8116L);
		gift.put("store", 12);
		gift.put("price", 8800);
		List<Map<String, Object>> maps = List.of(gift);

		service.applyForSkuMaps(38L, 129L, maps);

		assertFalse(gift.containsKey("is_total_store"));
		assertEquals(20, gift.get("store"));
		assertEquals(12, gift.get("logistics_store"));
		assertEquals(19900, gift.get("price"));
	}

	@Test
	void applyForSkuMaps_presaleSupplier_keepsPresaleStock_notPlatformStore() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(true);
		di.setStore(0L);
		di.setPrice(0L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 8116L, 129L)).thenReturn(di);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 8116L);
		row.put("supplier_id", 7L);
		row.put("is_presale", Boolean.TRUE);
		row.put("presale_stock", 8);
		row.put("store", 8);
		row.put("price", 8800);

		service.applyForSkuMaps(38L, 129L, List.of(row));

		assertEquals(8, row.get("store"));
		assertEquals(8, row.get("logistics_store"));
		assertEquals(8800, row.get("price"));
	}

	@Test
	void applyForSkuMaps_presale_writesPresaleFrozenOntoStoreFrozen() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(true);
		di.setStore(0L);
		di.setPrice(0L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 8116L, 129L)).thenReturn(di);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 8116L);
		row.put("supplier_id", 7L);
		row.put("is_presale", Boolean.TRUE);
		row.put("presale_stock", 8);
		row.put("presale_stock_frozen", 3);
		row.put("store", 8);
		row.put("price", 8800);

		service.applyForSkuMaps(38L, 129L, List.of(row));

		assertEquals(8, row.get("store"));
		assertEquals(3, row.get("store_frozen"));
		assertEquals(3, row.get("presale_stock_frozen"));
	}

	@Test
	void applyForSkuMaps_supplierSku_usesShopPriceAndMergedStock() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(true);
		di.setStore(0L);
		di.setPrice(999L);
		when(distributorItemSkuInfoForStoreService.findRow(38L, 8116L, 129L)).thenReturn(di);

		EffectiveSource source = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 129L, 8116L)).thenReturn(source);
		when(onlineRuleInventoryService.mergedBook(source, 38L, 129L, 8116L)).thenReturn(8);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 8116L);
		row.put("supplier_id", 7L);
		row.put("store", 55);
		row.put("price", 8800);
		row.put("approve_status", "onsale");

		service.applyForSkuMaps(38L, 129L, List.of(row));

		assertEquals(999, row.get("price"));
		assertEquals(8, row.get("store"));
		assertEquals(55, row.get("logistics_store"));
	}

	@Test
	void applyForSkuMaps_platform_ignoresTotalStore_keepsItemsStore() {
		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(true);
		di.setStore(5L);
		di.setPrice(19900L);
		when(distributorItemSkuInfoForStoreService.findRow(88L, 8116L, 129L)).thenReturn(di);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 8116L);
		row.put("store", 120);
		row.put("is_total_store", true);
		service.applyForSkuMaps(88L, 129L, List.of(row));

		assertFalse(row.containsKey("is_total_store"));
		assertEquals(120, row.get("store"));
		assertEquals(19900, row.get("price"));
		assertFalse(row.containsKey("logistics_store"));
	}

	@Test
	void applyForSkuMaps_noRel_noop() {
		when(distributorItemSkuInfoForStoreService.findRow(38L, 8116L, 129L)).thenReturn(null);

		Map<String, Object> gift = new LinkedHashMap<>();
		gift.put("item_id", 8116L);
		gift.put("store", 0);
		service.applyForSkuMaps(38L, 129L, List.of(gift));

		assertNull(gift.get("is_total_store"));
		assertEquals(0, gift.get("store"));
	}
}
