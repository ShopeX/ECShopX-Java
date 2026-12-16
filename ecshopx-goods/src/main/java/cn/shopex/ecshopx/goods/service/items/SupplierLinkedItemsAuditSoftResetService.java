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
import cn.shopex.ecshopx.goods.search.DefaultItemIdResolver;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 供应商内容变更后，将已关联平台池/店铺副本软回写为待审（不改销售状态）。
 */
@Service
public class SupplierLinkedItemsAuditSoftResetService {

	private final SupplierItemsRepository supplierItemsRepository;
	private final ItemsRepository itemsRepository;
	private final GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	public SupplierLinkedItemsAuditSoftResetService(
			SupplierItemsRepository supplierItemsRepository,
			ItemsRepository itemsRepository,
			GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout) {
		this.supplierItemsRepository = supplierItemsRepository;
		this.itemsRepository = itemsRepository;
		this.goodsSearchIndexDirtyFanout = goodsSearchIndexDirtyFanout;
	}

	public void softResetBySupplierGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return;
		}
		List<SupplierItems> skus = supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId);
		softResetBySupplierRows(companyId, skus);
	}

	public void softResetBySupplierItemIds(long companyId, Collection<Long> supplierItemIds) {
		if (companyId <= 0L || supplierItemIds == null || supplierItemIds.isEmpty()) {
			return;
		}
		List<Long> ids = supplierItemIds.stream()
				.filter(Objects::nonNull)
				.filter(id -> id > 0L)
				.distinct()
				.toList();
		if (ids.isEmpty()) {
			return;
		}
		softResetLinked(companyId, ids);
	}

	public void softResetBySupplierRows(long companyId, Collection<SupplierItems> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		List<Long> supplierItemIds = rows.stream()
				.filter(Objects::nonNull)
				.map(SupplierItems::getItemId)
				.filter(Objects::nonNull)
				.filter(id -> id > 0L)
				.distinct()
				.toList();
		softResetLinked(companyId, supplierItemIds);
	}

	private void softResetLinked(long companyId, List<Long> supplierItemIds) {
		if (supplierItemIds.isEmpty()) {
			return;
		}
		List<Items> linked = itemsRepository.listByCompanyIdAndSupplierItemIds(companyId, supplierItemIds);
		if (linked == null || linked.isEmpty()) {
			return;
		}
		List<Long> itemIds = linked.stream()
				.map(Items::getItemId)
				.filter(Objects::nonNull)
				.filter(id -> id > 0L)
				.distinct()
				.toList();
		if (itemIds.isEmpty()) {
			return;
		}
		itemsRepository.updateAuditByCompanyAndItemIds(companyId, itemIds, "submitting", "", 0);
		Set<Long> defaultItemIds = new LinkedHashSet<>();
		for (Items row : linked) {
			long def = DefaultItemIdResolver.resolve(row);
			if (def > 0L) {
				defaultItemIds.add(def);
			}
		}
		for (long defaultItemId : defaultItemIds) {
			goodsSearchIndexDirtyFanout.scheduleUpsertForDefaultItem(companyId, defaultItemId);
		}
	}
}
