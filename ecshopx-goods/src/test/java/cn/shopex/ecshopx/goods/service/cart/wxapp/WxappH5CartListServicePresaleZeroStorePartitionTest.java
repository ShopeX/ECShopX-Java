package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.service.items.ItemAvailableStoreResolver;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** 零库存分区：进行中预售应保留在 valid（fastbuy 下单路径）。 */
@ExtendWith(MockitoExtension.class)
class WxappH5CartListServicePresaleZeroStorePartitionTest {

	@Mock PresaleCartSellableSupport presaleCartSellableSupport;
	@Mock ItemAvailableStoreResolver itemAvailableStoreResolver;
	@Mock GoodsPresaleConfigRepository goodsPresaleConfigRepository;

	private WxappH5CartListService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappH5CartListService(
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						null,
						itemAvailableStoreResolver,
						null,
						goodsPresaleConfigRepository,
						presaleCartSellableSupport, org.mockito.Mockito.mock(cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver.class));
	}

	@Test
	void partitionZeroStore_presaleStockPositive_keepsLineInValid() throws Exception {
		when(presaleCartSellableSupport.activePresaleSellableByItemId(anyLong(), any())).thenReturn(Map.of(10625L, 2));

		Map<String, Object> line = new HashMap<>();
		line.put("item_id", 10625L);
		line.put("activity_type", "normal");
		line.put("cart_id", 1L);
		List<Map<String, Object>> valid = new ArrayList<>(List.of(line));
		List<Map<String, Object>> invalid = new ArrayList<>();

		Method m =
				WxappH5CartListService.class.getDeclaredMethod(
						"partitionZeroStoreValidLines",
						long.class,
						List.class,
						List.class,
						List.class,
						List.class);
		m.setAccessible(true);
		m.invoke(service, 38L, valid, invalid, new ArrayList<>(), List.of());

		assertThat(valid).containsExactly(line);
		assertThat(invalid).isEmpty();
	}
}