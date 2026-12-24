package cn.shopex.ecshopx.goods.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsExtConfig;
import cn.shopex.ecshopx.goods.mapper.GoodsExtConfigMapper;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository.ExtPatch;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class GoodsExtConfigRepositoryTest {

	@BeforeAll
	static void initMybatisPlusTableInfo() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, GoodsExtConfig.class);
	}

	@Mock private GoodsExtConfigMapper mapper;

	private GoodsExtConfigRepository repository;

	@BeforeEach
	void setUp() {
		repository = new GoodsExtConfigRepository(mapper);
	}

	@Test
	void findGoodsIdByCompanyAndUrlKey_returnsGoodsIdOrNull() {
		assertNull(repository.findGoodsIdByCompanyAndUrlKey(1L, ""));

		GoodsExtConfig hit = new GoodsExtConfig();
		hit.setGoodsId(101L);
		when(mapper.selectOne(any())).thenReturn(hit);
		assertEquals(101L, repository.findGoodsIdByCompanyAndUrlKey(1L, "openmove"));
	}

	@Test
	void existsUrlKeyExcludingGoods_returnsTrueOnConflict() {
		assertFalse(repository.existsUrlKeyExcludingGoods(1L, null, 101L));

		GoodsExtConfig conflict = new GoodsExtConfig();
		conflict.setId(9L);
		when(mapper.selectOne(any())).thenReturn(conflict);
		assertTrue(repository.existsUrlKeyExcludingGoods(1L, "openmove", 101L));
	}

	@Test
	void mapUrlKeyByCompanyAndGoodsIds_returnsTrimmedNonEmptyMap() {
		GoodsExtConfig r1 = new GoodsExtConfig();
		r1.setGoodsId(101L);
		r1.setUrlKey("openmove");
		when(mapper.selectList(any())).thenReturn(List.of(r1));

		Map<Long, String> map = repository.mapUrlKeyByCompanyAndGoodsIds(1L, List.of(101L, 102L));
		assertEquals(Map.of(101L, "openmove"), map);
	}

	@Test
	void upsertPatch_skipsInsertWhenNoExistingRowAndAllValuesCleared() {
		when(mapper.selectOne(any())).thenReturn(null);
		ExtPatch clearOnly =
				new ExtPatch(true, null, true, null, true, null, false, null, false, null, false, null);

		repository.upsertPatch(1L, 101L, clearOnly);

		verify(mapper, never()).insert(any(GoodsExtConfig.class));
		verify(mapper, never()).update(any(), any());
	}

	@Test
	void upsertPatch_insertsNewRowAndTranslatesDuplicateKeyException() {
		when(mapper.selectOne(any())).thenReturn(null);
		ExtPatch setSlug =
				new ExtPatch(
						true, "openmove", false, null, true, "https://cdn/s.png", true, "标题", true, "描述", false, null);
		when(mapper.insert(any(GoodsExtConfig.class))).thenThrow(new DuplicateKeyException("uk_goods_ext_company_urlkey"));

		ResourceException ex =
				assertThrows(ResourceException.class, () -> repository.upsertPatch(1L, 101L, setSlug));
		assertTrue(ex.getMessage().contains("openmove"));
	}

	@Test
	void upsertPatch_existingRow_updatesViaLambdaUpdateWrapperIncludingNullClear() {
		GoodsExtConfig existing = new GoodsExtConfig();
		existing.setId(5L);
		existing.setCompanyId(1L);
		existing.setGoodsId(101L);
		existing.setUrlKey("openmove");
		when(mapper.selectOne(any())).thenReturn(existing);

		ExtPatch clearSlug =
				new ExtPatch(true, null, false, null, false, null, false, null, false, null, false, null);
		repository.upsertPatch(1L, 101L, clearSlug);

		verify(mapper).update(isNull(), any());
	}

	@Test
	void deleteByCompanyAndGoodsId_deletesMatchingRow() {
		repository.deleteByCompanyAndGoodsId(1L, 101L);
		verify(mapper).delete(any());
	}
}
