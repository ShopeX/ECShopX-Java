package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.dispatch.ItemStoreUpdatedEventBusPublisher;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class ItemAvailableStoreResolverFrozenTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), Items.class);
	}

	@Mock private StringRedisTemplate redisTemplate;
	@Mock private ValueOperations<String, String> valueOps;
	@Mock private ItemWarningStoreRedisAccessor itemWarningStoreRedisAccessor;
	@Mock private ItemsMapper itemsMapper;
	@Mock private DistributorItemsMapper distributorItemsMapper;
	@Mock private ItemStoreUpdatedEventBusPublisher itemStoreUpdatedEventBusPublisher;

	@Test
	void availableStoreSubtractsFrozen() {
		ItemAvailableStoreResolver resolver = new ItemAvailableStoreResolver(
				mock(SupplierItemStoreService.class),
				mock(cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver.class),
				mock(OnlineRuleInventoryService.class));
		Map<String, Object> ctx = new LinkedHashMap<>();
		ctx.put("store", 10);
		ctx.put("store_frozen", 3);
		assertEquals(7, resolver.resolveAvailable(1L, "logistics", ctx));
	}

	@Test
	void overwriteBookStockKeepsFrozen() {
		when(redisTemplate.opsForValue()).thenReturn(valueOps);
		Items item = new Items();
		item.setCompanyId(1L);
		item.setItemId(16L);
		item.setStore(10);
		item.setStoreFrozen(3);
		when(itemsMapper.selectOne(any())).thenReturn(item);
		when(itemsMapper.update(isNull(), any())).thenReturn(1);

		ItemStoreService service =
				new ItemStoreService(
						redisTemplate,
						itemWarningStoreRedisAccessor,
						itemsMapper,
						distributorItemsMapper,
						itemStoreUpdatedEventBusPublisher);
		service.adjustBookStock(1L, 16L, 20, 0L);

		assertEquals(3, item.getStoreFrozen());
		verify(valueOps).set("item_store:16", "17");
		verify(itemStoreUpdatedEventBusPublisher).publish(16L, 20, 0L);
	}
}
