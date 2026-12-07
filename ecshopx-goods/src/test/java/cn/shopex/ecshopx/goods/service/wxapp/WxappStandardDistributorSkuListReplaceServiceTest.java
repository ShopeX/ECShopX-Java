package cn.shopex.ecshopx.goods.service.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.cart.salesperson.SalespersonCartDistributorSkuReplaceService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappStandardDistributorSkuListReplaceServiceTest {

	@Mock ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	@Mock SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService;
	@Mock OnlineRuleInventoryService onlineRuleInventoryService;

	private WxappStandardDistributorSkuListReplaceService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappStandardDistributorSkuListReplaceService(
						itemsCategoryDistributorIdResolver, salespersonCartDistributorSkuReplaceService,
						onlineRuleInventoryService);
	}

	@Test
	void applyIfNeeded_standardWithStoreOnsale_delegatesToSkuReplace() {
		when(itemsCategoryDistributorIdResolver.resolveProductModel(38L)).thenReturn("standard");
		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("is_can_sale", Boolean.TRUE);
		params.put("distributor_id", 3370L);
		LinkedHashMap<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 8254L);
		row.put("price", 10000);
		row.put("store", 3);
		row.put("is_total_store", true);
		List<Map<String, Object>> list = new java.util.ArrayList<>();
		list.add(row);
		row.put("goods_can_sale", true);
		row.put("approve_status", "onsale");

		// ECX-11188/F-235：规则感知合并可售（未命中覆盖规则 → 全局，池库存 3）
		when(onlineRuleInventoryService.mergedSellableBatch(
				eq(38L), eq(3370L), org.mockito.ArgumentMatchers.anyList()))
				.thenReturn(java.util.Map.of(8254L, 3));

		service.applyIfNeeded(38L, params, list);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<Map<String, Object>>> listCaptor = ArgumentCaptor.forClass(List.class);
		verify(salespersonCartDistributorSkuReplaceService).apply(eq(38L), eq(3370L), listCaptor.capture());
		assertThat(listCaptor.getValue()).isSameAs(list);
		assertThat(row.get("v_store")).isEqualTo(1);
		assertThat(row.containsKey("is_total_store")).isFalse();
	}

	@Test
	void applyIfNeeded_skipsWhenIsCanSaleMissing() {
		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("distributor_id", 3370L);
		List<Map<String, Object>> list = List.of(Map.of("item_id", 1L));

		service.applyIfNeeded(38L, params, list);

		verify(salespersonCartDistributorSkuReplaceService, org.mockito.Mockito.never()).apply(org.mockito.ArgumentMatchers.anyLong(),
				org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyList());
	}

	@Test
	void dropNonSellableRowsForStandardStoreList_removesDelistedAndInstockRows() {
		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("is_can_sale", Boolean.TRUE);
		LinkedHashMap<String, Object> delisted = new LinkedHashMap<>();
		delisted.put("item_id", 1L);
		delisted.put("goods_can_sale", false);
		delisted.put("approve_status", "onsale");
		LinkedHashMap<String, Object> instock = new LinkedHashMap<>();
		instock.put("item_id", 2L);
		instock.put("goods_can_sale", true);
		instock.put("approve_status", "instock");
		LinkedHashMap<String, Object> sellable = new LinkedHashMap<>();
		sellable.put("item_id", 3L);
		sellable.put("goods_can_sale", true);
		sellable.put("approve_status", "onsale");
		List<Map<String, Object>> list =
				new java.util.ArrayList<>(List.of(delisted, instock, sellable));

		service.dropNonSellableRowsForStandardStoreList(params, list);

		assertThat(list).extracting(r -> r.get("item_id")).containsExactly(3L);
	}
}