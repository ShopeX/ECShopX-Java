package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.pointsmall.domain.PointsmallItems;
import cn.shopex.ecshopx.pointsmall.mapper.PointsmallItemsMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PointsmallCartSkuLoadServiceFrozenTest {

	@Mock private PointsmallItemsMapper pointsmallItemsMapper;

	private PointsmallCartSkuLoadService service;

	@BeforeEach
	void setUp() {
		service = new PointsmallCartSkuLoadService(pointsmallItemsMapper, new ObjectMapper());
	}

	@Test
	void querySkuPack_includesStoreFrozenOnRow() {
		PointsmallItems entity = new PointsmallItems();
		entity.setItemId(42L);
		entity.setCompanyId(1L);
		entity.setStore(10);
		entity.setStoreFrozen(10);
		entity.setApproveStatus("onsale");
		entity.setItemName("p");
		when(pointsmallItemsMapper.selectList(any())).thenReturn(List.of(entity));

		Map<String, Object> pack = service.querySkuPack(1L, List.of(42L));
		@SuppressWarnings("unchecked")
		Map<String, Object> row = ((List<Map<String, Object>>) pack.get("list")).get(0);
		assertEquals(10, row.get("store"));
		assertEquals(10, row.get("store_frozen"));
	}
}