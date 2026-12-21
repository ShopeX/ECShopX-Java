package cn.shopex.ecshopx.goods.service.distributor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.port.shuyun.ShuyunOpenPlatformProductSyncPort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import cn.shopex.ecshopx.distribution.service.distributor.dto.DistributorItemsUpdateColumnPatch;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.SearchIndexSyncScheduler;
import cn.shopex.ecshopx.goods.service.items.ItemStoreService;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DistributorItemsUpdateOrchestratorImplSearchIndexHookTest {

	@Mock
	private ItemsRepository itemsRepository;
	@Mock
	private SupplierItemsRepository supplierItemsRepository;
	@Mock
	private DistributorItemsRepository distributorItemsRepository;
	@Mock
	private ItemStoreService itemStoreService;
	@Mock
	private ShuyunOpenPlatformProductSyncPort openPlatformProductSyncPort;
	@Mock
	private SearchIndexSyncScheduler searchIndexSyncScheduler;

	private DistributorItemsUpdateOrchestratorImpl orchestrator;

	@BeforeEach
	void setUp() {
		orchestrator =
				new DistributorItemsUpdateOrchestratorImpl(
						itemsRepository,
						supplierItemsRepository,
						distributorItemsRepository,
						itemStoreService,
						openPlatformProductSyncPort,
						searchIndexSyncScheduler);
	}

	@Test
	void shouldScheduleSearchIndexUpsert_whenOnlyIsCanSaleChanges() {
		DistributorItemsUpdateColumnPatch patch =
				new DistributorItemsUpdateColumnPatch(Optional.of(false), Optional.empty(), Optional.empty(), Optional.empty());

		Boolean scheduled =
				ReflectionTestUtils.invokeMethod(orchestrator, "shouldScheduleSearchIndexUpsert", patch);

		assertThat(scheduled).isTrue();
	}

	@Test
	void scheduleSearchIndexUpsertForRows_schedulesPerStoreDefaultItem() {
		DistributorItems row = new DistributorItems();
		row.setDistributorId(269L);
		row.setItemId(10621L);
		row.setDefaultItemId(10621L);

		ReflectionTestUtils.invokeMethod(orchestrator, "scheduleSearchIndexUpsertForRows", 38L, List.of(row));

		verify(searchIndexSyncScheduler).scheduleUpsert(38L, 269L, 10621L);
	}
	@org.junit.jupiter.params.ParameterizedTest
	@org.junit.jupiter.params.provider.CsvSource({"price,2500", "store,12"})
	void update_supplierShopItem_allowsLocalPriceAndStore(String field, long value) {
		cn.shopex.ecshopx.goods.domain.Items supplierItem = new cn.shopex.ecshopx.goods.domain.Items();
		supplierItem.setItemId(10621L);
		supplierItem.setSupplierItemId(512);
		supplierItem.setSupplierId(9);
		org.mockito.Mockito.lenient().when(itemsRepository.listItemIdSupplierItemIdByCompanyAndItemId(38L, 10621L))
				.thenReturn(List.of(supplierItem));
		DistributorItems row = new DistributorItems();
		row.setDistributorId(269L);
		row.setItemId(10621L);
		row.setDefaultItemId(10621L);
		org.mockito.Mockito.when(distributorItemsRepository.listForUpdateByFilter(org.mockito.ArgumentMatchers.any()))
				.thenReturn(List.of(row));
		java.util.Map<String, Object> params = new java.util.LinkedHashMap<>();
		params.put("distributor_id", 269L);
		params.put("item_id", 10621L);
		params.put(field, value);

		orchestrator.update(new org.springframework.mock.web.MockHttpServletRequest(),
				java.util.Map.of("company_id", 38L), params);

		org.mockito.ArgumentCaptor<DistributorItemsUpdateColumnPatch> patch =
				org.mockito.ArgumentCaptor.forClass(DistributorItemsUpdateColumnPatch.class);
		verify(distributorItemsRepository).updateByFilterWithGoodsCanSaleSync(
				org.mockito.ArgumentMatchers.any(), patch.capture());
		if ("price".equals(field)) {
			assertThat(patch.getValue().price()).contains(2500L);
		} else {
			assertThat(patch.getValue().store()).contains(12L);
			verify(itemStoreService).adjustBookStock(38L, 10621L, 12, 269L);
		}
		if ("price".equals(field)) {
			verify(searchIndexSyncScheduler).scheduleUpsert(38L, 269L, 10621L);
		}
	}

}