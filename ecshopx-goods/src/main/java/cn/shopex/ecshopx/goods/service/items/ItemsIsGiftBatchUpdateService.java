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
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleGiftMutexService;
import cn.shopex.ecshopx.promotions.service.ItemCreatePromotionGuardService;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ItemsIsGiftBatchUpdateService {

	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;
	private final ItemCreatePromotionGuardService itemCreatePromotionGuardService;
	private final GoodsPresaleGiftMutexService presaleGiftMutexService;
	private final GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;
	private final SupplierLinkedItemsAuditSoftResetService softResetService;

	public ItemsIsGiftBatchUpdateService(
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			ItemCreatePromotionGuardService itemCreatePromotionGuardService,
			GoodsPresaleGiftMutexService presaleGiftMutexService,
			GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout,
			SupplierLinkedItemsAuditSoftResetService softResetService) {
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.itemCreatePromotionGuardService = itemCreatePromotionGuardService;
		this.presaleGiftMutexService = presaleGiftMutexService;
		this.goodsSearchIndexDirtyFanout = goodsSearchIndexDirtyFanout;
		this.softResetService = softResetService;
	}

	public void batchUpdateItemGift(long companyId, String operatorType, List<Long> goodsIds, String statusRaw) {
		String op = operatorType == null ? "" : operatorType.trim();
		boolean supplier = "supplier".equalsIgnoreCase(op);
		if (goodsIds == null || goodsIds.isEmpty()) {
			return;
		}
		for (Long goodsId : goodsIds) {
			if (goodsId == null) {
				continue;
			}
			if (supplier) {
				updateOneSupplierGoodsGift(companyId, goodsId, statusRaw);
			} else {
				updateOneGoodsGift(companyId, goodsId, statusRaw);
			}
		}
	}

	private void updateOneSupplierGoodsGift(long companyId, long goodsId, String statusRaw) {
		if ("false".equals(statusRaw)) {
			List<SupplierItems> listPositivePrice =
					supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, true);
			List<SupplierItems> listAll = supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
			if (listAll.isEmpty()) {
				return;
			}
			if (listPositivePrice.size() != listAll.size()) {
				throw new ResourceException("存在价格设置为0元的商品无法设置为非赠品，请检查后再次提交");
			}
			supplierItemsRepository.updateIsGiftByCompanyAndGoodsId(companyId, goodsId, false);
			dualWriteLinkedPlatformIsGift(companyId, listAll, false);
			supplierItemsRepository.updateAuditStatusByGoodsId(companyId, goodsId, "submitting");
			supplierItemsRepository.updateIsSyncPlatformByGoodsId(companyId, goodsId, 0);
			softResetService.softResetBySupplierRows(companyId, listAll);
			return;
		}
		if ("true".equals(statusRaw)) {
			List<SupplierItems> listAll = supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
			if (listAll.isEmpty()) {
				return;
			}
			List<Long> itemIds = listAll.stream()
					.map(SupplierItems::getItemId)
					.filter(Objects::nonNull)
					.distinct()
					.toList();
			itemCreatePromotionGuardService.checkNotFinishedActivityValid(companyId, true, itemIds, List.of(goodsId));
			supplierItemsRepository.updateIsGiftByCompanyAndGoodsId(companyId, goodsId, true);
			dualWriteLinkedPlatformIsGift(companyId, listAll, true);
			supplierItemsRepository.updateAuditStatusByGoodsId(companyId, goodsId, "submitting");
			supplierItemsRepository.updateIsSyncPlatformByGoodsId(companyId, goodsId, 0);
			softResetService.softResetBySupplierRows(companyId, listAll);
		}
	}

	private void dualWriteLinkedPlatformIsGift(long companyId, List<SupplierItems> supplierRows, boolean isGift) {
		List<Long> supplierSkuIds = supplierRows.stream()
				.map(SupplierItems::getItemId)
				.filter(Objects::nonNull)
				.distinct()
				.toList();
		if (supplierSkuIds.isEmpty()) {
			return;
		}
		List<Items> linked = itemsRepository.listByCompanyIdAndSupplierItemIds(companyId, supplierSkuIds);
		if (linked.isEmpty()) {
			return;
		}
		List<Long> platformItemIds = linked.stream()
				.map(Items::getItemId)
				.filter(Objects::nonNull)
				.distinct()
				.toList();
		itemsRepository.updateIsGiftByCompanyAndItemIds(companyId, platformItemIds, isGift);
		// 供应商路径随后 softReset 会扇出一次；此处不调度，避免同一 default_item 双倍同步 ES。
	}

	private void updateOneGoodsGift(long companyId, long goodsId, String statusRaw) {
		if ("false".equals(statusRaw)) {
			List<Items> listPositivePrice = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, true);
			List<Items> listAll = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
			if (listPositivePrice.size() != listAll.size()) {
				throw new ResourceException("存在价格设置为0元的商品无法设置为非赠品，请检查后再次提交");
			}
			itemsRepository.updateIsGiftByCompanyAndGoodsId(companyId, goodsId, false);
			scheduleSearchIndexUpserts(companyId, listAll);
			return;
		}
		if ("true".equals(statusRaw)) {
			List<Items> listAll = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
			if (listAll.isEmpty()) {
				return;
			}
			// F-210 AC-002/AC-003：预售商品不得设置为赠品（服务端原子拒绝，覆盖旧页面/批量）
			presaleGiftMutexService.assertCanEnableGift(companyId, goodsId);
			List<Long> itemIds = listAll.stream()
					.map(Items::getItemId)
					.filter(Objects::nonNull)
					.distinct()
					.toList();
			itemCreatePromotionGuardService.checkNotFinishedActivityValid(companyId, true, itemIds, List.of(goodsId));
			itemsRepository.updateIsGiftByCompanyAndGoodsId(companyId, goodsId, true);
			scheduleSearchIndexUpserts(companyId, listAll);
		}
	}

	private void scheduleSearchIndexUpserts(long companyId, List<Items> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		Set<Long> defaultItemIds = new LinkedHashSet<>();
		for (Items row : rows) {
			long def = DefaultItemIdResolver.resolve(row);
			if (def > 0) {
				defaultItemIds.add(def);
			}
		}
		for (long defaultItemId : defaultItemIds) {
			goodsSearchIndexDirtyFanout.scheduleUpsertForDefaultItem(companyId, defaultItemId);
		}
	}
}
