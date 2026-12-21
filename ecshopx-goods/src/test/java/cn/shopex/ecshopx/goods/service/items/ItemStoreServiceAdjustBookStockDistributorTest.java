package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.dispatch.ItemStoreUpdatedEventBusPublisher;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

@ExtendWith(MockitoExtension.class)
class ItemStoreServiceAdjustBookStockDistributorTest {

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), Items.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), DistributorItems.class);
	}

	@Mock private StringRedisTemplate redisTemplate;
	@Mock private ItemWarningStoreRedisAccessor itemWarningStoreRedisAccessor;
	@Mock private ItemsMapper itemsMapper;
	@Mock private DistributorItemsMapper distributorItemsMapper;
	@Mock private ItemStoreUpdatedEventBusPublisher itemStoreUpdatedEventBusPublisher;

	@Test
	void missingDistributorRel_failsWithoutUpdatingHeadquarters() {
		when(distributorItemsMapper.selectOne(any())).thenReturn(null);

		ItemStoreService service =
				new ItemStoreService(
						redisTemplate,
						itemWarningStoreRedisAccessor,
						itemsMapper,
						distributorItemsMapper,
						itemStoreUpdatedEventBusPublisher);

		assertThrows(
				ResourceException.class,
				() -> service.adjustBookStock(1L, 16L, 20, 99L));
		verify(itemsMapper, never()).update(isNull(), any());
	}
}