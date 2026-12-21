package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.domain.SupplierItemsUpdatePatch;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierItemsAdminBatchUpdateServiceFrozenGuardTest {

	@Mock private SupplierItemsRepository supplierItemsRepository;
	@Mock private SupplierLinkedItemsAuditSoftResetService softResetService;
	@Mock private ItemsRepository itemsRepository;
	@Mock private GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;
	@Mock private SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout;
	@Mock private SupplierItemStoreService supplierItemStoreService;

	private SupplierItemsAdminBatchUpdateService service;

	@BeforeEach
	void setUp() {
		service =
				new SupplierItemsAdminBatchUpdateService(
						supplierItemsRepository,
						softResetService,
						itemsRepository,
						goodsSearchIndexDirtyFanout,
						supplierStoreSearchIndexFanout,
						supplierItemStoreService);
	}

	@Test
	void batchUpdate_storeBelowFrozen_rejectedBeforeDbWrite() {
		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setItemIdsOrNull(List.of(9L));
		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setStore(5);

		SupplierItems row = new SupplierItems();
		row.setItemId(9L);
		row.setStore(20);
		row.setStoreFrozen(10);

		when(supplierItemsRepository.countByCompanyGoodsOrItem(anyLong(), any(), any(), any(), any()))
				.thenReturn(1L);
		when(supplierItemsRepository.findByItemId(9L)).thenReturn(row);

		assertThrows(ResourceException.class, () -> service.batchUpdateItems(1L, filter, patch));
		verify(supplierItemsRepository, never())
				.updateAllByCompanyGoodsOrItem(
						org.mockito.ArgumentMatchers.anyLong(),
						org.mockito.ArgumentMatchers.isNull(),
						org.mockito.ArgumentMatchers.isNull(),
						org.mockito.ArgumentMatchers.isNull(),
						org.mockito.ArgumentMatchers.isNull(),
						org.mockito.ArgumentMatchers.any());
	}
}