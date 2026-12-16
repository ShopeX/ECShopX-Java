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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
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
class SupplierItemsAdminBatchUpdateServiceIsMarketTest {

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
	void isMarketOffSetsInstockWithoutTouchingAuditStatusOrSyncFlag() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), eq(1), isNull()))
				.thenReturn(1L);
		SupplierItems sku = new SupplierItems();
		sku.setItemId(9001L);
		sku.setGoodsId(274L);
		sku.setIsMarket(1);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(38L, 274L)).thenReturn(List.of(sku));
		Items linked = new Items();
		linked.setItemId(8222L);
		linked.setDefaultItemId(8222L);
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(38L, List.of(9001L))).thenReturn(List.of(linked));

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));

		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setMarketColumnPresent(true);
		patch.setIsMarketValueRaw("0");
		patch.setIsMarket(0);

		service.batchUpdateItems(38L, filter, patch);

		ArgumentCaptor<SupplierItemsUpdatePatch> patchCaptor =
				ArgumentCaptor.forClass(SupplierItemsUpdatePatch.class);
		verify(supplierItemsRepository)
				.updateAllByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), eq(1), isNull(), patchCaptor.capture());

		SupplierItemsUpdatePatch written = patchCaptor.getValue();
		assertEquals(0, written.getIsMarket());
		assertEquals("instock", written.getApproveStatus());
		assertNull(written.getAuditStatus());
		verify(supplierItemsRepository, never()).updateIsSyncPlatformByGoodsId(anyLong(), anyLong(), anyInt());
		verify(softResetService, never()).softResetBySupplierRows(anyLong(), org.mockito.ArgumentMatchers.any());
		verify(itemsRepository)
				.updateIsMarketAndApproveStatusByCompanyAndItemIds(38L, List.of(8222L), 0, "instock");
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(38L, 8222L);
	}

	@Test
	void isMarketOnSetsOnsaleWithoutTouchingAuditStatusOrSyncFlag() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), eq(0), isNull()))
				.thenReturn(1L);
		SupplierItems sku = new SupplierItems();
		sku.setItemId(9001L);
		sku.setGoodsId(274L);
		sku.setIsMarket(0);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(38L, 274L)).thenReturn(List.of(sku));
		Items linked = new Items();
		linked.setItemId(8222L);
		linked.setDefaultItemId(8222L);
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(38L, List.of(9001L))).thenReturn(List.of(linked));

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));

		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setMarketColumnPresent(true);
		patch.setIsMarketValueRaw("1");
		patch.setIsMarket(1);

		service.batchUpdateItems(38L, filter, patch);

		ArgumentCaptor<SupplierItemsUpdatePatch> patchCaptor =
				ArgumentCaptor.forClass(SupplierItemsUpdatePatch.class);
		verify(supplierItemsRepository)
				.updateAllByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), eq(0), isNull(), patchCaptor.capture());

		SupplierItemsUpdatePatch written = patchCaptor.getValue();
		assertEquals(1, written.getIsMarket());
		assertEquals("onsale", written.getApproveStatus());
		assertNull(written.getAuditStatus());
		verify(supplierItemsRepository, never()).updateIsSyncPlatformByGoodsId(anyLong(), anyLong(), anyInt());
		verify(itemsRepository)
				.updateIsMarketAndApproveStatusByCompanyAndItemIds(38L, List.of(8222L), 1, "onsale");
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(38L, 8222L);
	}

	@Test
	void storeOnlyDoesNotMarkSyncPlatformDirty() {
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
		patch.setStore(10);

		service.batchUpdateItems(38L, filter, patch);

		verify(supplierItemsRepository, never()).updateIsSyncPlatformByGoodsId(anyLong(), anyLong(), anyInt());
		verify(supplierItemStoreService).saveSupplierItemStore(9001L, 10);
		verify(supplierStoreSearchIndexFanout).scheduleForSupplierItemIds(38L, List.of(9001L));
	}

	@Test
	void isMarketWithStoreDoesNotMarkSyncPlatformDirty() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), eq(0), isNull()))
				.thenReturn(1L);
		SupplierItems sku = new SupplierItems();
		sku.setItemId(9001L);
		sku.setGoodsId(274L);
		sku.setIsMarket(0);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(38L, 274L)).thenReturn(List.of(sku));
		Items linked = new Items();
		linked.setItemId(8222L);
		linked.setDefaultItemId(8222L);
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(38L, List.of(9001L))).thenReturn(List.of(linked));

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));

		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setMarketColumnPresent(true);
		patch.setIsMarketValueRaw("1");
		patch.setIsMarket(1);
		patch.setStore(10);

		service.batchUpdateItems(38L, filter, patch);

		verify(supplierItemsRepository, never()).updateIsSyncPlatformByGoodsId(anyLong(), anyLong(), anyInt());
	}

	@Test
	void isMarketWithPriceStillMarksSyncPlatformDirty() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), eq(1), isNull()))
				.thenReturn(1L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(38L, 274L)).thenReturn(List.of());

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));

		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setMarketColumnPresent(true);
		patch.setIsMarketValueRaw("0");
		patch.setIsMarket(0);
		patch.setPrice(9900);

		service.batchUpdateItems(38L, filter, patch);

		verify(supplierItemsRepository).updateIsSyncPlatformByGoodsId(38L, 274L, 0);
		verify(softResetService).softResetBySupplierRows(eq(38L), eq(List.of()));
	}

	@Test
	void priceOnlyStillMarksSyncPlatformDirty() {
		when(supplierItemsRepository.countByCompanyGoodsOrItem(
						eq(38L), eq(List.of(274L)), isNull(), isNull(), isNull()))
				.thenReturn(1L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(38L, 274L)).thenReturn(List.of());

		SupplierItemsAdminBatchUpdateService.SupplierItemsFilter filter =
				new SupplierItemsAdminBatchUpdateService.SupplierItemsFilter();
		filter.setGoodsIdsOrNull(List.of(274L));

		SupplierItemsUpdatePatch patch = new SupplierItemsUpdatePatch();
		patch.setPrice(9900);

		service.batchUpdateItems(38L, filter, patch);

		verify(supplierItemsRepository).updateIsSyncPlatformByGoodsId(38L, 274L, 0);
		verify(softResetService).softResetBySupplierRows(eq(38L), eq(List.of()));
	}
}
