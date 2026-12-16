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

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/** 供应商库存变更后，按关联平台 {@code default_item_id} 全店 fanout 刷 ES（重算 has_stock）。 */
@Service
public class SupplierStoreSearchIndexFanout {

	private final ItemsRepository itemsRepository;
	private final GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	public SupplierStoreSearchIndexFanout(
			ItemsRepository itemsRepository, GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout) {
		this.itemsRepository = itemsRepository;
		this.goodsSearchIndexDirtyFanout = goodsSearchIndexDirtyFanout;
	}

	public void scheduleForSupplierItemIds(long companyId, Collection<Long> supplierItemIds) {
		if (companyId <= 0L || supplierItemIds == null || supplierItemIds.isEmpty()) {
			return;
		}
		List<Long> ids =
				supplierItemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
		if (ids.isEmpty()) {
			return;
		}
		List<Items> linked = itemsRepository.listByCompanyIdAndSupplierItemIds(companyId, ids);
		Set<Long> defaultItemIds = new LinkedHashSet<>();
		for (Items row : linked) {
			if (row.getDefaultItemId() != null && row.getDefaultItemId() > 0L) {
				defaultItemIds.add(row.getDefaultItemId());
			} else if (row.getItemId() != null && row.getItemId() > 0L) {
				defaultItemIds.add(row.getItemId());
			}
		}
		for (Long defaultItemId : defaultItemIds) {
			goodsSearchIndexDirtyFanout.scheduleUpsertForDefaultItem(companyId, defaultItemId);
		}
	}
}
