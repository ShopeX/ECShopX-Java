package cn.shopex.ecshopx.goods.service.operatorcart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import cn.shopex.ecshopx.common.operatorcart.dto.OperatorCartSkuRowDto;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OperatorCartFastBuyShopStockTest {

	@Test
	void platformModelAlwaysZeroShopStock() {
		Map<String, Object> item = Map.of("store", 5, "is_total_store", false);
		assertEquals(0, OperatorCartFastBuyFacadeImpl.resolveShopStockForFastBuy(10L, "platform", item));
	}

	@Test
	void headquartersShipmentZeroShopStock() {
		Map<String, Object> item = Map.of("store", 5, "is_total_store", true);
		assertEquals(0, OperatorCartFastBuyFacadeImpl.resolveShopStockForFastBuy(10L, "standard", item));
	}

	@Test
	void platformSkuToItemInfo_omitsTotalStoreFlags() {
		OperatorCartSkuRowDto sku = new OperatorCartSkuRowDto();
		sku.setItemId(1L);
		sku.setStore(9);
		sku.setLogisticsStore(2);
		sku.setIsTotalStore(true);
		sku.setDistributorStore(3);
		Map<String, Object> row = OperatorCartFastBuyFacadeImpl.skuToItemInfo(sku, "platform");
		assertFalse(row.containsKey("is_total_store"));
		assertFalse(row.containsKey("distributor_store"));
		assertEquals(9, row.get("store"));
	}

	@Test
	void storeShipmentUsesItemStore() {
		Map<String, Object> item = new HashMap<>();
		item.put("store", 4);
		item.put("is_total_store", false);
		assertEquals(4, OperatorCartFastBuyFacadeImpl.resolveShopStockForFastBuy(10L, "standard", item));
	}

	@Test
	void legacyFastBuy_usesLocalBookNotCombinedDisplay() {
		Map<String, Object> item = new HashMap<>();
		item.put("store", 30);
		item.put("local_store_book", 0);
		item.put("store_frozen", 0);
		item.put("is_total_store", false);
		assertEquals(0, OperatorCartFastBuyFacadeImpl.resolveShopStockForFastBuy(10L, "bbc", item));
	}

	@Test
	void legacyFastBuy_platformPoolSubtractsLogisticsFrozen() {
		Map<String, Object> item = new HashMap<>();
		item.put("logistics_store", 8);
		item.put("logistics_store_frozen", 3);
		assertEquals(
				5,
				cn.shopex.ecshopx.goods.service.items.OnsalePlatformStoreSupport.resolvePlatformAvailableForSkuRow(item));
	}
}
