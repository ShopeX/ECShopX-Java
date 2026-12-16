/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.domain.SupplierItemsUpdatePatch;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierItemsAdminBatchUpdateServiceContentResubmitTest {

	@Mock
	private SupplierItemsRepository supplierItemsRepository;

	@Mock
	private SupplierLinkedItemsAuditSoftResetService softResetService;

	@Mock
	private ItemsRepository itemsRepository;

	@Mock
	private GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	@Mock
	private SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout;

	@Mock
	private SupplierItemStoreService supplierItemStoreService;

	@InjectMocks
	private SupplierItemsAdminBatchUpdateService service;

	@Test
	void priceChangeForcesSubmittingAndSoftResetsLinkedItems() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), isNull(), isNull()))
				.thenReturn(1L);
		SupplierItems sku = new SupplierItems();
		sku.setItemId(9001L);
		sku.setGoodsId(274L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(38L, 274L)).thenReturn(List.of(sku));

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));
		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setPrice(9900);

		service.batchUpdateItems(38L, filter, patch);

		ArgumentCaptor<SupplierItemsUpdatePatch> patchCaptor =
				ArgumentCaptor.forClass(SupplierItemsUpdatePatch.class);
		verify(supplierItemsRepository)
				.updateAllByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), isNull(), isNull(), patchCaptor.capture());
		assertEquals("submitting", patchCaptor.getValue().getAuditStatus());
		verify(supplierItemsRepository).updateIsSyncPlatformByGoodsId(38L, 274L, 0);
		verify(softResetService).softResetBySupplierRows(eq(38L), any());
	}

	@Test
	void intentionalProcessingSubmitDoesNotForceSubmittingOrSoftReset() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), isNull(), eq(List.of("submiting", "submitting", "rejected"))))
				.thenReturn(1L);

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));
		filter.setAuditStatusInOrNull(List.of("submiting", "submitting", "rejected"));
		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setAuditStatus("processing");

		service.batchUpdateItems(38L, filter, patch);

		ArgumentCaptor<SupplierItemsUpdatePatch> patchCaptor =
				ArgumentCaptor.forClass(SupplierItemsUpdatePatch.class);
		verify(supplierItemsRepository)
				.updateAllByCompanyGoodsOrItem(
						eq(38L),
						eq(List.of(274L)),
						isNull(),
						isNull(),
						eq(List.of("submiting", "submitting", "rejected")),
						patchCaptor.capture());
		assertEquals("processing", patchCaptor.getValue().getAuditStatus());
		verify(supplierItemsRepository).updateIsSyncPlatformByGoodsId(38L, 274L, 0);
		verify(softResetService, never()).softResetBySupplierRows(anyLong(), any());
		verify(softResetService, never()).softResetBySupplierGoodsId(anyLong(), anyLong());
	}
}
