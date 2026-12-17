package cn.shopex.ecshopx.goods.service.items;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.mapper.SupplierItemsMapper;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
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
class SupplierItemStoreServiceMirrorTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, SupplierItems.class);
	}

	@Mock StringRedisTemplate redisTemplate;
	@Mock ValueOperations<String, String> valueOperations;
	@Mock SupplierItemsRepository supplierItemsRepository;
	@Mock SupplierItemsMapper supplierItemsMapper;
	@Mock SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout;

	SupplierItemStoreService service;

	@BeforeEach
	void setUp() {
		service =
				new SupplierItemStoreService(
						redisTemplate,
						supplierItemsRepository,
						supplierItemsMapper,
						supplierStoreSearchIndexFanout);
	}

	@Test
	void minusSupplierItemStore_doesNotMirrorPlatformItems_andFansOutSearchIndex() {
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.increment("supplier_item_store:282", -1L)).thenReturn(995L);
		when(supplierItemsMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

		service.minusSupplierItemStore(282L, 1, 38L);

		verify(supplierStoreSearchIndexFanout).scheduleForSupplierItemIds(eq(38L), eq(java.util.List.of(282L)));
		verify(supplierItemsMapper).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void resolveSupplierItemStore_ignoresIsMarketOff() {
		SupplierItems row = new SupplierItems();
		row.setItemId(282L);
		row.setStore(42);
		row.setIsMarket(0);
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.get("supplier_item_store:282")).thenReturn(null);
		when(supplierItemsRepository.getByItemIdAndCompany(282L, 38L)).thenReturn(row);

		org.assertj.core.api.Assertions.assertThat(service.resolveSupplierItemStore(38L, 282L)).isEqualTo(42);
		verify(supplierStoreSearchIndexFanout, never()).scheduleForSupplierItemIds(anyLong(), anyCollection());
	}
	@Test
	void deductionDatabaseFailureCompensatesSupplierRedis() {
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.increment("supplier_item_store:282", -2L)).thenReturn(3L);
		when(supplierItemsMapper.update(any(), any(LambdaUpdateWrapper.class)))
				.thenThrow(new IllegalStateException("database unavailable"));
		org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
				() -> service.minusSupplierItemStore(282L, 2, 38L));
		verify(valueOperations).increment("supplier_item_store:282", 2L);
		verify(supplierStoreSearchIndexFanout, never()).scheduleForSupplierItemIds(anyLong(), anyCollection());
	}

	@Test
	void missingSupplierRowCompensatesRedis() {
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.increment("supplier_item_store:282", -2L)).thenReturn(3L);
		org.junit.jupiter.api.Assertions.assertThrows(cn.shopex.ecshopx.common.exception.ResourceException.class,
				() -> service.minusSupplierItemStore(282L, 2, 38L));
		verify(valueOperations).increment("supplier_item_store:282", 2L);
	}

}
