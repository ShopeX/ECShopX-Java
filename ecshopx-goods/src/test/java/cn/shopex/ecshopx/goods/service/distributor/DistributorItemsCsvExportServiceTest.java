package cn.shopex.ecshopx.goods.service.distributor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DistributorItemsCsvExportServiceTest {

	@Test
	@DisplayName("导出表头：店铺名称前置，门店/平台价库存分列，去掉店铺库存开关列")
	void buildTitles_inventoryRuleColumns() {
		LinkedHashMap<String, String> titles =
				DistributorItemsCsvExportService.buildTitles(List.of(), List.of());

		List<String> keys = new ArrayList<>(titles.keySet());
		assertEquals(
				List.of(
						"distributor_name",
						"item_name",
						"item_bn",
						"store",
						"platform_store",
						"is_can_sale",
						"price",
						"platform_price",
						"barcode",
						"market_price",
						"cost_price"),
				keys);

		assertEquals("店铺名称", titles.get("distributor_name"));
		assertEquals("门店库存", titles.get("store"));
		assertEquals("平台库存", titles.get("platform_store"));
		assertEquals("门店上架状态", titles.get("is_can_sale"));
		assertEquals("门店价格", titles.get("price"));
		assertEquals("平台价格", titles.get("platform_price"));
		assertFalse(titles.containsKey("is_total_store"));
	}
}
