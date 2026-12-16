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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsSortUpdateServiceSupplierSyncFlagTest {

	@Mock
	private ItemsRepository itemsRepository;

	@Mock
	private SupplierItemsRepository supplierItemsRepository;

	@InjectMocks
	private ItemsSortUpdateService service;

	@Test
	void supplierSortDoesNotMarkSyncPlatformDirty() {
		SupplierItems row = new SupplierItems();
		row.setCompanyId(38L);
		row.setGoodsId(336L);
		when(supplierItemsRepository.findByItemId(336L)).thenReturn(row);

		service.setItemsSort(38L, 336L, 2, "supplier");

		verify(supplierItemsRepository).updateOneByItemId(eq(336L), eq(38L), any(SupplierItems.class));
		verify(supplierItemsRepository, never()).updateIsSyncPlatformByGoodsId(anyLong(), anyLong(), anyInt());
	}
}
