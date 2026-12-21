package cn.shopex.ecshopx.goods.service.distributor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DistributorItemsRelListCoreServiceVStoreFrozenTest {

	@Test
	void nonStandardVStore_zeroWhenBookPositiveButFullyFrozen() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("store", 10);
		row.put("store_frozen", 10);
		DistributorItemsRelListCoreService.applyNonStandardVStore(row);
		assertEquals(0, row.get("v_store"));
		assertEquals(10, row.get("store"));
	}
}