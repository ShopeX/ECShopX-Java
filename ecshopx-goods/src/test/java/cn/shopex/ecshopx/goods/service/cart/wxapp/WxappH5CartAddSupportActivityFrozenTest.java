package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WxappH5CartAddSupportActivityFrozenTest {

	@Test
	void activitySellable_subtractsFrozenFromBook() {
		Map<String, Object> cell = new LinkedHashMap<>();
		cell.put("store", 10);
		cell.put("activity_store_frozen", 10);
		assertEquals(0, WxappH5CartAddSupport.activitySellableFromPromotionCell(cell));
	}

	@Test
	void activitySellable_rejectsBuyWhenFrozenEqualsBook() {
		Map<String, Object> cell = new LinkedHashMap<>();
		cell.put("store", 10);
		cell.put("activity_store_frozen", 10);
		assertThrows(
				cn.shopex.ecshopx.common.exception.ResourceException.class,
				() -> WxappH5CartAddSupport.assertActivityBuyable(cell, 1));
	}
}