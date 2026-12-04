package cn.shopex.ecshopx.common.goods;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GoodsPresaleListQueryFilterTest {

	@Test
	void resolvePresaleGoodsFilter_standardCases() {
		assertThat(GoodsPresaleListQueryFilter.resolvePresaleGoodsFilter(Map.of("is_presale", "1"))).isEqualTo(1);
		assertThat(GoodsPresaleListQueryFilter.resolvePresaleGoodsFilter(Map.of("is_presale", 0))).isEqualTo(0);
		assertThat(GoodsPresaleListQueryFilter.resolvePresaleGoodsFilter(Map.of("exclude_presale", "1"))).isEqualTo(0);
		LinkedHashMap<String, Object> both = new LinkedHashMap<>();
		both.put("is_presale", "1");
		both.put("exclude_presale", "1");
		assertThat(GoodsPresaleListQueryFilter.resolvePresaleGoodsFilter(both)).isEqualTo(1);
		assertThat(GoodsPresaleListQueryFilter.resolvePresaleGoodsFilter(Map.of("is_presale", "2"))).isNull();
	}

	@Test
	void existsSqlUsesCorrectTableColumn() {
		assertThat(GoodsPresaleListQueryFilter.EXISTS_SQL_ITEMS).contains("items.goods_id");
		assertThat(GoodsPresaleListQueryFilter.EXISTS_SQL_SUPPLIER_ITEMS).contains("supplier_items.goods_id");
	}
}