package cn.shopex.ecshopx.goods.service.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WxappGoodsItemsDetailActivityMergeServiceFrozenTest {

	@Test
	void applyActivityBranchToDetail_overlaysActivityFrozenWithActivityStore() {
		WxappGoodsItemsDetailActivityMergeService service = new WxappGoodsItemsDetailActivityMergeService();
		Map<String, Object> sku = new LinkedHashMap<>();
		sku.put("item_id", 11L);
		sku.put("store", 20);
		sku.put("store_frozen", 4);
		sku.put("act_price", 100);
		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("item_id", 11L);
		detail.put("store", 20);
		detail.put("store_frozen", 4);
		detail.put("spec_items", List.of(sku));

		Map<String, Object> cell = new LinkedHashMap<>();
		cell.put("item_id", 11L);
		cell.put("store", 8);
		cell.put("activity_store_frozen", 3);
		cell.put("activity_price", 90);
		cell.put("limit_num", 1);
		cell.put("seckill_id", 7L);

		Map<String, Object> promotion = new LinkedHashMap<>();
		promotion.put("activity_type", "seckill");
		promotion.put("list", Map.of("11", cell));
		promotion.put("info", Map.of());

		Map<String, Object> out =
				service.applyActivityBranchToDetail(
						detail, promotion, 11L, 1L, 1L, 1L, (SkuValidMarketingActivityService) null);

		assertEquals(8, ((Number) out.get("store")).intValue());
		assertEquals(3, ((Number) out.get("store_frozen")).intValue());
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> specs = (List<Map<String, Object>>) out.get("spec_items");
		assertEquals(8, ((Number) specs.get(0).get("store")).intValue());
		assertEquals(3, ((Number) specs.get(0).get("store_frozen")).intValue());
		assertEquals(3L, ((Number) out.get("item_total_store_frozen")).longValue());
	}
}
