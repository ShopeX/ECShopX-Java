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

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsBatchUpdateStoreOrchestratorSupplierAuditTest {

	@Mock
	private SupplierItemsRepository supplierItemsRepository;

	@Mock
	private ItemsRepository itemsRepository;

	@Mock
	private ItemStoreService itemStoreService;

	@Mock
	private SupplierItemStoreService supplierItemStoreService;

	@Mock
	private SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout;

	@InjectMocks
	private ItemsBatchUpdateStoreOrchestrator orchestrator;

	@Test
	void supplierStoreBatchDoesNotTouchAuditStatus() {
		SupplierItems si = new SupplierItems();
		si.setItemId(9001L);
		when(supplierItemsRepository.listByCompanyAndProductKey(38L, 337L, true)).thenReturn(List.of(si));

		orchestrator.batchUpdate(38L, "supplier", List.of(new ItemStoreBatchRow(337L, 12, true)));

		verify(supplierItemsRepository).updateStoreByCompanyAndProductKey(38L, 337L, true, 12);
		verify(supplierItemsRepository, never())
				.updateAuditStatusByCompanyAndProductKey(anyLong(), anyLong(), anyBoolean(), anyString());
		verify(supplierItemStoreService).saveSupplierItemStore(9001L, 12);
		verify(supplierStoreSearchIndexFanout).scheduleForSupplierItemIds(38L, List.of(9001L));
	}
}
