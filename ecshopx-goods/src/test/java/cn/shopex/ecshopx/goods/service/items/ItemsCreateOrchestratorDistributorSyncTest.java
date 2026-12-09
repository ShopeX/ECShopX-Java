package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsCreateOrchestratorDistributorSyncTest {

	@Mock
	private PlatformItemsAddService platformItemsAddService;

	@Mock
	private SupplierItemsAddService supplierItemsAddService;

	@Mock
	private DistributorGoodsSyncService distributorGoodsSyncService;

	@Mock
	private GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	@InjectMocks
	private ItemsCreateOrchestrator sut;

	@Test
	void platformPath_afterAddItems_callsSyncGoodsWithCompanyAndReturnedItemId() {
		Map<String, Object> params = new HashMap<>();
		params.put("company_id", 7001L);
		when(platformItemsAddService.addItemsTransactional(any())).thenReturn(88_001L);

		sut.createItemsReturningItemId(params);

		verify(distributorGoodsSyncService).syncGoods(7001L, 88_001L);
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(7001L, 88_001L);
		verifyNoInteractions(supplierItemsAddService);
	}

	@Test
	void platformPath_nullCompanyId_doesNotThrow_andSyncsWithZero() {
		Map<String, Object> params = new HashMap<>();
		when(platformItemsAddService.addItemsTransactional(any())).thenReturn(88_002L);

		sut.createItemsReturningItemId(params);

		verify(distributorGoodsSyncService).syncGoods(0L, 88_002L);
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(0L, 88_002L);
	}

	@Test
	void supplierPath_addsItemsOnly_neverSyncGoods() {
		Map<String, Object> params = new HashMap<>();
		params.put("supplier_id", 99L);

		sut.createItemsReturningItemId(params);

		verify(supplierItemsAddService).addItemsTransactional(eq(params));
		verify(distributorGoodsSyncService, never()).syncGoods(anyLong(), anyLong());
		verifyNoInteractions(platformItemsAddService);
	}

	@Test
	void supplierPath_returnsGoodsIdWrittenBackByAddService() {
		Map<String, Object> params = new HashMap<>();
		params.put("supplier_id", 99L);
		doAnswer(inv -> {
			@SuppressWarnings("unchecked")
			Map<String, Object> p = inv.getArgument(0);
			p.put("goods_id", 7101L);
			return null;
		}).when(supplierItemsAddService).addItemsTransactional(any());

		long returned = sut.createItemsReturningItemId(params);

		assertThat(returned).isEqualTo(7101L);
		assertThat(params.get("goods_id")).isEqualTo(7101L);
	}
}