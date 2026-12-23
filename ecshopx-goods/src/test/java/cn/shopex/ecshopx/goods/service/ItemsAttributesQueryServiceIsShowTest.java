package cn.shopex.ecshopx.goods.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsAttributesQueryServiceIsShowTest {

	@Mock private ItemsAttributesRepository itemsAttributesRepository;
	@Mock private ItemsAttributeValuesRepository itemsAttributeValuesRepository;
	@Mock private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	@Mock private ItemsAttributesMultiLangApplier itemsAttributesMultiLangApplier;

	private ItemsAttributesQueryService service;

	@BeforeEach
	void setUp() {
		service =
				new ItemsAttributesQueryService(
						itemsAttributesRepository,
						itemsAttributeValuesRepository,
						itemsCategoryDistributorIdResolver,
						itemsAttributesMultiLangApplier);
		when(itemsAttributesRepository.selectPageByFilter(
						eq(1L), eq("item_params"), any(), isNull(), isNull(), isNull(), isNull(), eq(1), eq(10)))
				.thenReturn(new Page<>());
	}

	@Test
	void getAttrList_withIsShow_forwardsTrimmedValueToRepository() {
		service.getAttrList(1L, 0L, "item_params", " false ", null, List.of(), null, 1, 10, "zh-CN");

		verify(itemsAttributesRepository)
				.selectPageByFilter(1L, "item_params", "false", null, null, null, null, 1, 10);
	}

	@Test
	void getAttrList_legacyOverload_forwardsNullIsShow() {
		service.getAttrList(1L, 0L, "item_params", null, List.of(), null, 1, 10, "zh-CN");

		verify(itemsAttributesRepository)
				.selectPageByFilter(1L, "item_params", null, null, null, null, null, 1, 10);
	}
}
