package cn.shopex.ecshopx.goods.openapi.thirdapi.v2;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.openapi.OpenapiItemsV2FailException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.items.ItemStoreService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OpenapiThirdApiV2ItemStoreUpdateFrozenGuardTest {

	@Mock private ItemsRepository itemsRepository;
	@Mock private ItemStoreService itemStoreService;
	@Mock private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	private OpenapiThirdApiV2ItemStoreUpdateService service;

	@BeforeEach
	void setUp() {
		service =
				new OpenapiThirdApiV2ItemStoreUpdateService(
						itemsRepository, itemStoreService, itemsCategoryDistributorIdResolver);
		when(itemsCategoryDistributorIdResolver.resolveProductModel(anyLong())).thenReturn("bbc");
	}

	@Test
	void decreaseRejectedWhenResultBelowFrozen_keepsDbUntouched() {
		Items item = new Items();
		item.setItemId(16L);
		item.setStore(12);
		item.setStoreFrozen(10);
		when(itemsRepository.findByItemBnAndCompany(eq("BN1"), eq(1L))).thenReturn(item);

		Map<String, Object> params = new LinkedHashMap<>();
		params.put("item_code", "BN1");
		params.put("decrease_store", 5);

		assertThrows(OpenapiItemsV2FailException.class, () -> service.executeUpdateStore(1L, params));
		verify(itemsRepository, never()).adjustItemStoreByCompanyAndItemBn(anyLong(), anyString(), org.mockito.ArgumentMatchers.anyInt());
		verify(itemStoreService, never()).adjustBookStock(anyLong(), anyLong(), org.mockito.ArgumentMatchers.anyInt(), anyLong());
	}
}