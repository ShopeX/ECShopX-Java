package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.dispatch.ItemStoreUpdatedEventBusPublisher;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class ItemStoreServiceMinusSearchIndexTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, Items.class);
		TableInfoHelper.initTableInfo(assistant, DistributorItems.class);
	}

	@Mock private StringRedisTemplate redisTemplate;
	@Mock private ValueOperations<String, String> valueOps;
	@Mock private ItemWarningStoreRedisAccessor itemWarningStoreRedisAccessor;
	@Mock private ItemsMapper itemsMapper;
	@Mock private DistributorItemsMapper distributorItemsMapper;
	@Mock private ItemStoreUpdatedEventBusPublisher itemStoreUpdatedEventBusPublisher;

	private ItemStoreService service;

	@BeforeEach
	void setUp() {
		when(redisTemplate.opsForValue()).thenReturn(valueOps);
		service =
				new ItemStoreService(
						redisTemplate,
						itemWarningStoreRedisAccessor,
						itemsMapper,
						distributorItemsMapper,
						itemStoreUpdatedEventBusPublisher);
	}

	@Test
	void minusItemStore_publishesStoreUpdatedForSearchIndex() {
		when(valueOps.increment(eq("item_store:16"), eq(-2L))).thenReturn(8L);
		when(itemsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

		assertThat(service.minusItemStore(16L, 2, 0L, false, 1L)).isTrue();
		verify(itemStoreUpdatedEventBusPublisher).publish(16L, 8, 0L);
	}
}
