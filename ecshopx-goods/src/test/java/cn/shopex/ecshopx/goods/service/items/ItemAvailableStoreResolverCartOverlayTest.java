package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ItemAvailableStoreResolverCartOverlayTest {

	@Test
	void cartOverlay_usesLocalBookBeforeCombine_notCombinedStoreMinusFrozen() {
		ItemAvailableStoreResolver resolver =
				new ItemAvailableStoreResolver(
						mock(SupplierItemStoreService.class),
						mock(ItemsCategoryDistributorIdResolver.class),
						mock(OnlineRuleInventoryService.class));
		Map<String, Object> ctx = new HashMap<>();
		ctx.put("is_total_store", false);
		ctx.put("cart_local_store_book", 0);
		ctx.put("store", 30);
		ctx.put("store_frozen", 0);
		ctx.put("logistics_store", 30);
		assertEquals(30, resolver.resolveAvailableForCartDisplay(1L, ctx));
	}
}