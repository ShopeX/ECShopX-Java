package cn.shopex.ecshopx.goods.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ItemsCategoryRowMapsHasCustomSortTest {

	@Test
	void fromFlexibleMap_hasCustomSort_outputsStringFlag() {
		Map<String, Object> raw = baseRaw();
		raw.put("has_custom_sort", 1);

		Map<String, Object> out = ItemsCategoryRowMaps.fromFlexibleMap(raw);

		assertEquals("1", out.get("has_custom_sort"));
		assertEquals("1", out.get("has_children"));
	}

	@Test
	void fromFlexibleMap_hasCustomSortZero_outputsZero() {
		Map<String, Object> raw = baseRaw();
		raw.put("has_custom_sort", 0L);

		Map<String, Object> out = ItemsCategoryRowMaps.fromFlexibleMap(raw);

		assertEquals("0", out.get("has_custom_sort"));
	}

	@Test
	void fromFlexibleMap_withoutHasCustomSort_omitsKey() {
		Map<String, Object> out = ItemsCategoryRowMaps.fromFlexibleMap(baseRaw());

		assertFalse(out.containsKey("has_custom_sort"));
	}

	private static Map<String, Object> baseRaw() {
		Map<String, Object> raw = new LinkedHashMap<>();
		raw.put("category_id", 7241L);
		raw.put("company_id", 1L);
		raw.put("category_name", "骨传导旗舰");
		raw.put("parent_id", 7240L);
		raw.put("category_level", 3);
		raw.put("has_children", 1);
		return raw;
	}
}
