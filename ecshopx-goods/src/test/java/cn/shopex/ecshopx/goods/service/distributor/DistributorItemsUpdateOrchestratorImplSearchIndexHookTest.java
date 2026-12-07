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
}