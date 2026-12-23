package cn.shopex.ecshopx.goods.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsAttributeCategoriesServiceTest {

	@Mock private ItemsAttributeCategoriesRepository categoriesRepository;
	@Mock private ItemsAttributesRepository itemsAttributesRepository;

	private ItemsAttributeCategoriesService service;

	@BeforeEach
	void setUp() {
		service = new ItemsAttributeCategoriesService(categoriesRepository, itemsAttributesRepository);
	}

	@Test
	void create_blankName_rejected() {
		assertEquals("请填写分类名称",
				assertThrows(BadRequestException.class, () -> service.create(1L, "  ")).getMessage());
		verify(categoriesRepository, never()).insert(any());
	}

	@Test
	void create_duplicateName_rejected() {
		when(categoriesRepository.existsByCompanyAndName(1L, "基础参数", null)).thenReturn(true);
		assertEquals("参数分类名称不能重复",
				assertThrows(ResourceException.class, () -> service.create(1L, "基础参数")).getMessage());
	}

	@Test
	void create_success_returnsRow() {
		when(categoriesRepository.existsByCompanyAndName(1L, "基础参数", null)).thenReturn(false);
		org.mockito.Mockito.doAnswer(inv -> {
			ItemsAttributeCategories e = inv.getArgument(0);
			e.setAttributeCategoryId(9L);
			return null;
		}).when(categoriesRepository).insert(any());
		Map<String, Object> row = service.create(1L, " 基础参数 ");
		assertEquals(9L, row.get("attribute_category_id"));
		assertEquals("基础参数", row.get("category_name"));
	}

	@Test
	void delete_withParams_rejected() {
		ItemsAttributeCategories category = new ItemsAttributeCategories();
		category.setAttributeCategoryId(9L);
		when(categoriesRepository.selectByCompanyAndId(1L, 9L)).thenReturn(category);
		when(itemsAttributesRepository.countByCompanyAndAttributeCategoryId(1L, 9L)).thenReturn(2L);
		assertEquals("该分类下有参数，请先处理关联的参数",
				assertThrows(ResourceException.class, () -> service.delete(1L, 9L)).getMessage());
		verify(categoriesRepository, never()).deleteByCompanyAndId(1L, 9L);
	}

	@Test
	void delete_withoutParams_deletes() {
		ItemsAttributeCategories category = new ItemsAttributeCategories();
		category.setAttributeCategoryId(9L);
		when(categoriesRepository.selectByCompanyAndId(1L, 9L)).thenReturn(category);
		when(itemsAttributesRepository.countByCompanyAndAttributeCategoryId(1L, 9L)).thenReturn(0L);
		service.delete(1L, 9L);
		verify(categoriesRepository).deleteByCompanyAndId(1L, 9L);
	}
}
