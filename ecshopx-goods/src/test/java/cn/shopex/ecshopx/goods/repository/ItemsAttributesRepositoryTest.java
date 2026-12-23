package cn.shopex.ecshopx.goods.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.mapper.ItemsAttributesMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsAttributesRepositoryTest {

	@BeforeAll
	static void initMybatisPlusTableInfo() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, ItemsAttributes.class);
	}

	@Mock private ItemsAttributesMapper mapper;

	private ItemsAttributesRepository repository;

	@BeforeEach
	void setUp() {
		repository = new ItemsAttributesRepository(mapper);
		when(mapper.selectPage(any(), any())).thenReturn(new Page<>());
	}

	@Test
	void selectPageByFilter_withIsShowTrue_addsEqualityFilter() {
		repository.selectPageByFilter(1L, "item_params", " true ", null, null, null, 1, 10);

		LambdaQueryWrapper<ItemsAttributes> w = captureWrapper();
		assertTrue(w.getSqlSegment().contains("is_show"));
		assertTrue(w.getParamNameValuePairs().containsValue("true"));
		assertTrue(w.getParamNameValuePairs().containsValue("item_params"));
	}

	@Test
	void selectPageByFilter_withIsShowZeroAndOne_normalizesToBooleanString() {
		repository.selectPageByFilter(1L, "item_params", "0", null, null, null, 1, 10);

		LambdaQueryWrapper<ItemsAttributes> w = captureWrapper();
		assertTrue(w.getSqlSegment().contains("is_show"));
		assertTrue(w.getParamNameValuePairs().containsValue("false"));
	}

	@Test
	void selectPageByFilter_withoutIsShow_addsNoIsShowFilter() {
		repository.selectPageByFilter(1L, "item_params", "  ", null, null, null, 1, 10);

		LambdaQueryWrapper<ItemsAttributes> w = captureWrapper();
		assertFalse(w.getSqlSegment().contains("is_show"));
	}

	@Test
	void selectPageByFilter_legacyOverload_addsNoIsShowFilter() {
		repository.selectPageByFilter(1L, "brand", null, null, null, 1, 10);

		LambdaQueryWrapper<ItemsAttributes> w = captureWrapper();
		assertFalse(w.getSqlSegment().contains("is_show"));
	}

	@SuppressWarnings("unchecked")
	private LambdaQueryWrapper<ItemsAttributes> captureWrapper() {
		ArgumentCaptor<LambdaQueryWrapper<ItemsAttributes>> captor =
				ArgumentCaptor.forClass((Class) LambdaQueryWrapper.class);
		org.mockito.Mockito.verify(mapper).selectPage(any(), captor.capture());
		return captor.getValue();
	}
}
