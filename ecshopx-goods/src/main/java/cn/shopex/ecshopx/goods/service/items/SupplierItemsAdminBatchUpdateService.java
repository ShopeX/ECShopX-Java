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

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.DefaultItemIdResolver;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.domain.SupplierItemsUpdatePatch;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class SupplierItemsAdminBatchUpdateService {

	private final SupplierItemsRepository supplierItemsRepository;
	private final SupplierLinkedItemsAuditSoftResetService softResetService;
	private final ItemsRepository itemsRepository;
	private final GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;
	private final SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout;
	private final SupplierItemStoreService supplierItemStoreService;

	public SupplierItemsAdminBatchUpdateService(
			SupplierItemsRepository supplierItemsRepository,
			SupplierLinkedItemsAuditSoftResetService softResetService,
			ItemsRepository itemsRepository,
			GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout,
			SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout,
			SupplierItemStoreService supplierItemStoreService) {
		this.supplierItemsRepository = supplierItemsRepository;
		this.softResetService = softResetService;
		this.itemsRepository = itemsRepository;
		this.goodsSearchIndexDirtyFanout = goodsSearchIndexDirtyFanout;
		this.supplierStoreSearchIndexFanout = supplierStoreSearchIndexFanout;
		this.supplierItemStoreService = supplierItemStoreService;
	}

	public void batchUpdateItems(long companyId, SupplierItemsFilter filter, SupplierItemsUpdatePatch patch) {
		boolean marketPresent = patch.isMarketColumnPresent();
		if (marketPresent) {
			if (effectiveTruthy(patch.getIsMarketValueRaw())) {
				filter.setIsMarketEqOrNull(0);
				patch.setApproveStatus("onsale");
			} else {
				filter.setIsMarketEqOrNull(1);
				patch.setApproveStatus("instock");
			}
		}
		boolean contentResubmit = !shouldSkipSyncPlatformDirty(patch);
		boolean intentionalProcessing = "processing".equals(patch.getAuditStatus());
		if (contentResubmit && !intentionalProcessing) {
			patch.setAuditStatus("submitting");
		}
		long n = supplierItemsRepository.countByCompanyGoodsOrItem(
				companyId,
				filter.getGoodsIdsOrNull(),
				filter.getItemIdsOrNull(),
				filter.getIsMarketEqOrNull(),
				filter.getAuditStatusInOrNull());
		if (n == 0) {
			return;
		}
		// 开售回写须在 UPDATE 前按 filter（含 is_market）收集命中行，避免改完 is_market 后对不上
		List<SupplierItems> affected = marketPresent || patch.getStore() != null
				? collectSupplierRows(companyId, filter)
				: List.of();
		if (patch.getStore() != null) {
			int targetStore = patch.getStore();
			for (SupplierItems supplierRow : affected) {
				int frozen =
						supplierRow.getStoreFrozen() == null ? 0 : supplierRow.getStoreFrozen();
				if (targetStore < frozen) {
					throw new ResourceException("账面库存不能小于冻结数量");
				}
			}
		}
		supplierItemsRepository.updateAllByCompanyGoodsOrItem(
				companyId,
				filter.getGoodsIdsOrNull(),
				filter.getItemIdsOrNull(),
				filter.getIsMarketEqOrNull(),
				filter.getAuditStatusInOrNull(),
				patch);
		if (marketPresent) {
			int isMarket = effectiveTruthy(patch.getIsMarketValueRaw()) ? 1 : 0;
			String approveStatus = patch.getApproveStatus() != null ? patch.getApproveStatus() : (isMarket == 1 ? "onsale" : "instock");
			// 开售/停售仍豁免进审，但必须回写关联池/店上架态，否则 C 端仍按 onsale 展示。
			boolean fanoutEs = !contentResubmit || intentionalProcessing;
			propagateLinkedShelfStatus(companyId, affected, isMarket, approveStatus, fanoutEs);
		}
		if (patch.getStore() != null) {
			List<Long> supplierItemIds = affected.stream()
					.map(SupplierItems::getItemId)
					.filter(Objects::nonNull)
					.filter(id -> id > 0L)
					.distinct()
					.toList();
			int store = patch.getStore();
			for (Long supplierItemId : supplierItemIds) {
				supplierItemStoreService.adjustBookStock(companyId, supplierItemId, store);
			}
			supplierStoreSearchIndexFanout.scheduleForSupplierItemIds(companyId, supplierItemIds);
		}
		if (contentResubmit) {
			markSyncPlatformDirty(companyId, filter);
			if (!intentionalProcessing) {
				softResetService.softResetBySupplierRows(companyId, collectSupplierRows(companyId, filter));
			}
		}
	}

	private void propagateLinkedShelfStatus(
			long companyId,
			List<SupplierItems> rows,
			int isMarket,
			String approveStatus,
			boolean fanoutEs) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		List<Long> supplierItemIds = rows.stream()
				.map(SupplierItems::getItemId)
				.filter(Objects::nonNull)
				.filter(id -> id > 0L)
				.distinct()
				.toList();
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
		itemsRepository.updateIsMarketAndApproveStatusByCompanyAndItemIds(
				companyId, itemIds, isMarket, approveStatus);
		if (!fanoutEs) {
			return;
		}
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

	private List<SupplierItems> collectSupplierRows(long companyId, SupplierItemsFilter filter) {
		List<SupplierItems> rows = new ArrayList<>();
		List<Long> goodsIds = filter.getGoodsIdsOrNull();
		if (goodsIds != null) {
			Set<Long> seen = new LinkedHashSet<>();
			for (Long goodsId : goodsIds) {
				if (goodsId == null || goodsId <= 0L || !seen.add(goodsId)) {
					continue;
				}
				rows.addAll(supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId));
			}
		}
		List<Long> itemIds = filter.getItemIdsOrNull();
		if (itemIds != null) {
			Set<Long> seen = new LinkedHashSet<>();
			for (Long itemId : itemIds) {
				if (itemId == null || itemId <= 0L || !seen.add(itemId)) {
					continue;
				}
				var row = supplierItemsRepository.findByItemId(itemId);
				if (row != null) {
					rows.add(row);
				}
			}
		}
		Integer isMarketEq = filter.getIsMarketEqOrNull();
		if (isMarketEq != null) {
			rows.removeIf(r -> r.getIsMarket() == null || r.getIsMarket().intValue() != isMarketEq.intValue());
		}
		return rows;
	}

	/**
	 * 仅开售（及 is_market 联动的 approve_status）和/或库存变更时不打脏；价格/返利/审核等仍需重新同步平台。
	 */
	private static boolean shouldSkipSyncPlatformDirty(SupplierItemsUpdatePatch patch) {
		if (patch.getPrice() != null
				|| patch.getCostPrice() != null
				|| patch.getMarketPrice() != null
				|| patch.getRebate() != null
				|| patch.getRebateType() != null
				|| patch.getAuditStatus() != null) {
			return false;
		}
		if (patch.getApproveStatus() != null && !patch.isMarketColumnPresent()) {
			return false;
		}
		return patch.isMarketColumnPresent() || patch.getStore() != null;
	}

	private void markSyncPlatformDirty(long companyId, SupplierItemsFilter filter) {
		List<Long> goodsIds = filter.getGoodsIdsOrNull();
		if (goodsIds != null) {
			for (Long goodsId : goodsIds) {
				if (goodsId != null && goodsId > 0L) {
					supplierItemsRepository.updateIsSyncPlatformByGoodsId(companyId, goodsId, 0);
				}
			}
		}
		List<Long> itemIds = filter.getItemIdsOrNull();
		if (itemIds == null || itemIds.isEmpty()) {
			return;
		}
		for (Long itemId : itemIds) {
			if (itemId == null || itemId <= 0L) {
				continue;
			}
			var row = supplierItemsRepository.findByItemId(itemId);
			if (row != null && row.getGoodsId() != null && row.getGoodsId() > 0L) {
				supplierItemsRepository.updateIsSyncPlatformByGoodsId(companyId, row.getGoodsId(), 0);
			}
		}
	}

	/** Loose truthiness for raw is_market values (scalar cast semantics for filter branch). */
	private static boolean effectiveTruthy(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.longValue() != 0;
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (t.isEmpty() || "0".equals(t)) {
				return false;
			}
			if ("false".equalsIgnoreCase(t)) {
				return false;
			}
			return true;
		}
		return false;
	}

	public static final class SupplierItemsFilter {
		private List<Long> goodsIdsOrNull;
		private List<Long> itemIdsOrNull;
		private Integer isMarketEqOrNull;
		private List<String> auditStatusInOrNull;

		public List<Long> getGoodsIdsOrNull() {
			return goodsIdsOrNull;
		}

		public void setGoodsIdsOrNull(List<Long> goodsIdsOrNull) {
			this.goodsIdsOrNull = goodsIdsOrNull;
		}

		public List<Long> getItemIdsOrNull() {
			return itemIdsOrNull;
		}

		public void setItemIdsOrNull(List<Long> itemIdsOrNull) {
			this.itemIdsOrNull = itemIdsOrNull;
		}

		public Integer getIsMarketEqOrNull() {
			return isMarketEqOrNull;
		}

		public void setIsMarketEqOrNull(Integer isMarketEqOrNull) {
			this.isMarketEqOrNull = isMarketEqOrNull;
		}

		public List<String> getAuditStatusInOrNull() {
			return auditStatusInOrNull;
		}

		public void setAuditStatusInOrNull(List<String> auditStatusInOrNull) {
			this.auditStatusInOrNull = auditStatusInOrNull;
		}
	}
}
