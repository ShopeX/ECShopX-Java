package cn.shopex.ecshopx.goods.service.items;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

@ExtendWith(MockitoExtension.class)
class SupplierItemStoreServiceMirrorTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, Items.class);
	}

	@Mock StringRedisTemplate redisTemplate;
	@Mock ItemsRepository itemsRepository;
	@Mock ItemsMapper itemsMapper;
	@Mock ItemStoreService itemStoreService;

	SupplierItemStoreService service;

	@BeforeEach
	void setUp() {
		service =
				new SupplierItemStoreService(
						redisTemplate, null, null, itemsRepository, itemsMapper, itemStoreService);
	}

	@Test
	void mirrorPlatformItemsStore_updatesItemsAndRedisCache() {
		Items platform = new Items();
		platform.setItemId(6930L);
		platform.setCompanyId(38L);
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(38L, List.of(282L))).thenReturn(List.of(platform));
		when(itemsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

		service.mirrorPlatformItemsStore(38L, 282L, 996);

		verify(itemsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
		verify(itemStoreService).overwriteItemStore(6930L, 996, 0L);
	}
}