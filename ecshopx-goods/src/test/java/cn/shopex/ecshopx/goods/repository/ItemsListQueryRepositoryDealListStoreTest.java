package cn.shopex.ecshopx.goods.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsListQueryRepositoryDealListStoreTest {

	@Mock private ItemsMapper mapper;

	@Test
	void dealListStore_sumsBookAndFrozenByGoodsId() {
		Items sku1 = new Items();
		sku1.setGoodsId(1000L);
		sku1.setStore(10);
		sku1.setStoreFrozen(3);
		Items sku2 = new Items();
		sku2.setGoodsId(1000L);
		sku2.setStore(20);
		sku2.setStoreFrozen(4);
		when(mapper.selectList(any())).thenReturn(List.of(sku1, sku2));

		ItemsListQueryRepository repo = new ItemsListQueryRepository(mapper);
		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", 1000L);
		row.put("store", 10);
		row.put("store_frozen", 3);
		rows.add(row);

		repo.dealListStore(38L, rows);

		assertEquals(30, rows.get(0).get("store"));
		assertEquals(7, rows.get(0).get("store_frozen"));
	}
}
