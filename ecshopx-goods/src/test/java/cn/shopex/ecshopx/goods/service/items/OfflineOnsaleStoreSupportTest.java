package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleOverrideService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OfflineOnsaleStoreSupportTest {

	private static final long COMPANY = 38L;
	private static final long DIST = 129L;
	private static final long ITEM = 10624L;

	@Mock
	private InventoryRuleOverrideService inventoryRuleOverrideService;

	@Test
	void shopHasStock_clearsPlatformStore() {
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DIST, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL));
		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", ITEM);
		row.put("store", 5);
		row.put("platform_store", 100);
		rows.add(row);
		OfflineOnsaleStoreSupport.applyOfflineWarehouseStoreForOnsaleSkuList(
				COMPANY, DIST, rows, inventoryRuleOverrideService);
		assertEquals(0, rows.get(0).get("platform_store"));
		assertTrue((Boolean) rows.get(0).get("offline_warehouse_enabled"));
	}

	@Test
	void shopZero_warehouseRuleOn_exposesWarehousePool() {
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DIST, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL));
		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", ITEM);
		row.put("store", 0);
		row.put("platform_store", 7);
		rows.add(row);
		OfflineOnsaleStoreSupport.applyOfflineWarehouseStoreForOnsaleSkuList(
				COMPANY, DIST, rows, inventoryRuleOverrideService);
		assertEquals(7, rows.get(0).get("platform_store"));
		assertTrue((Boolean) rows.get(0).get("offline_warehouse_enabled"));
	}

	@Test
	void shopZero_warehouseRuleOff_clearsPlatformStore() {
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DIST, ITEM))
				.thenReturn(new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", ITEM);
		row.put("store", 0);
		row.put("platform_store", 7);
		rows.add(row);
		OfflineOnsaleStoreSupport.applyOfflineWarehouseStoreForOnsaleSkuList(
				COMPANY, DIST, rows, inventoryRuleOverrideService);
		assertEquals(0, rows.get(0).get("platform_store"));
		assertFalse((Boolean) rows.get(0).get("offline_warehouse_enabled"));
	}
}