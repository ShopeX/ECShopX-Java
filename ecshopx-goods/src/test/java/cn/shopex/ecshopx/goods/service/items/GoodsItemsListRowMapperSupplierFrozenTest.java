package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GoodsItemsListRowMapperSupplierFrozenTest {

	@Test
	void toRowFromSupplier_copiesStoreFrozen() {
		SupplierItems row = new SupplierItems();
		row.setItemId(8222L);
		row.setStore(100);
		row.setStoreFrozen(6);

		Map<String, Object> mapped = GoodsItemsListRowMapper.toRowFromSupplier(row, 8222L);

		assertEquals(100, ((Number) mapped.get("store")).intValue());
		assertEquals(6, ((Number) mapped.get("store_frozen")).intValue());
	}
}
