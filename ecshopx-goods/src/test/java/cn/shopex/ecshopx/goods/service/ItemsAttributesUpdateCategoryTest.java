package cn.shopex.ecshopx.goods.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

@ExtendWith(MockitoExtension.class)
class ItemsAttributesUpdateCategoryTest {

	@Mock private ItemsAttributesRepository itemsAttributesRepository;
	@Mock private ItemsAttributeValuesRepository itemsAttributeValuesRepository;
	@Mock private ItemRelAttributesRepository itemRelAttributesRepository;
	@Mock private ItemsAttributesMultiLangApplier multiLangApplier;
	@Mock private ItemsAttributeCategoriesRepository categoriesRepository;
	@Mock private PlatformTransactionManager transactionManager;

	@Test
	void legacyItemParams_withoutCategory_mustPickOnSave() {
		ItemsAttributesUpdateService service = new ItemsAttributesUpdateService(itemsAttributesRepository,
				itemsAttributeValuesRepository, itemRelAttributesRepository, multiLangApplier,
				new ItemsAttributeCategorySupport(categoriesRepository), transactionManager);
		ItemsAttributes legacy = new ItemsAttributes();
		legacy.setAttributeId(5L);
		legacy.setAttributeType("item_params");
		legacy.setAttributeCategoryId(null);
		when(itemsAttributesRepository.selectByCompanyAndAttributeId(1L, 5L)).thenReturn(legacy);

		assertEquals("请选择参数分类",
				assertThrows(BadRequestException.class,
						() -> service.updateAttr(1L, 5L, Map.of("attribute_name", "材质"), "zh-CN"))
						.getMessage());
	}
}
