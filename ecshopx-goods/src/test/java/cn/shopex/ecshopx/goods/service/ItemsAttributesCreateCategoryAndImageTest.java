package cn.shopex.ecshopx.goods.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeValues;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsAttributesCreateCategoryAndImageTest {

	@Mock private ItemsAttributesRepository itemsAttributesRepository;
	@Mock private ItemsAttributeValuesRepository itemsAttributeValuesRepository;
	@Mock private ItemsAttributesMultiLangApplier multiLangApplier;
	@Mock private ItemsAttributeCategoriesRepository categoriesRepository;

	private ItemsAttributesCreateService service;

	@BeforeEach
	void setUp() {
		service = new ItemsAttributesCreateService(itemsAttributesRepository, itemsAttributeValuesRepository, multiLangApplier,
				new ItemsAttributeCategorySupport(categoriesRepository));
	}

	@Test
	void itemParams_withoutCategory_rejected() {
		Map<String, Object> input = Map.of("attribute_type", "item_params", "attribute_name", "材质",
				"attribute_values", List.of(Map.of("attribute_value", "棉")));
		assertEquals("请选择参数分类",
				assertThrows(BadRequestException.class, () -> service.createAttr(1L, input, "zh-CN")).getMessage());
	}

	@Test
	void itemParams_withUnknownCategory_rejected() {
		when(categoriesRepository.selectByCompanyAndId(1L, 99L)).thenReturn(null);
		Map<String, Object> input = Map.of("attribute_type", "item_params", "attribute_name", "材质", "attribute_category_id", 99,
				"attribute_values", List.of(Map.of("attribute_value", "棉")));
		assertEquals("参数分类不存在",
				assertThrows(BadRequestException.class, () -> service.createAttr(1L, input, "zh-CN")).getMessage());
	}

	@Test
	void spec_withoutCategory_allowed() {
		stubInserts();
		Map<String, Object> input = Map.of("attribute_type", "item_spec", "attribute_name", "颜色",
				"attribute_values", List.of(Map.of("attribute_value", "红")));
		service.createAttr(1L, input, "zh-CN");
		ArgumentCaptor<ItemsAttributes> captor = ArgumentCaptor.forClass(ItemsAttributes.class);
		org.mockito.Mockito.verify(itemsAttributesRepository).insert(captor.capture());
		assertEquals(null, captor.getValue().getAttributeCategoryId());
	}

	@Test
	void itemParams_withCategory_andValueImageOptional() {
		ItemsAttributeCategories category = new ItemsAttributeCategories();
		category.setAttributeCategoryId(9L);
		when(categoriesRepository.selectByCompanyAndId(1L, 9L)).thenReturn(category);
		stubInserts();
		Map<String, Object> input = Map.of("attribute_type", "item_params", "attribute_name", "材质", "attribute_category_id", 9,
				"attribute_values", List.of(
						Map.of("attribute_value", "棉"),
						Map.of("attribute_value", "麻", "image_url", "https://img.example/a.png")));
		service.createAttr(1L, input, "zh-CN");

		ArgumentCaptor<ItemsAttributes> attrCaptor = ArgumentCaptor.forClass(ItemsAttributes.class);
		org.mockito.Mockito.verify(itemsAttributesRepository).insert(attrCaptor.capture());
		assertEquals(9L, attrCaptor.getValue().getAttributeCategoryId());

		ArgumentCaptor<ItemsAttributeValues> valueCaptor = ArgumentCaptor.forClass(ItemsAttributeValues.class);
		org.mockito.Mockito.verify(itemsAttributeValuesRepository, org.mockito.Mockito.times(2)).insert(valueCaptor.capture());
		// 参数值图片非必填：未传时为空串，传了原样保存
		assertEquals("", valueCaptor.getAllValues().get(0).getImageUrl());
		assertEquals("https://img.example/a.png", valueCaptor.getAllValues().get(1).getImageUrl());
	}

	private void stubInserts() {
		doAnswer(inv -> {
			ItemsAttributes e = inv.getArgument(0);
			e.setAttributeId(100L);
			return null;
		}).when(itemsAttributesRepository).insert(any());
		doAnswer(inv -> {
			ItemsAttributeValues e = inv.getArgument(0);
			e.setAttributeValueId(200L);
			return null;
		}).when(itemsAttributeValuesRepository).insert(any());
	}
}
