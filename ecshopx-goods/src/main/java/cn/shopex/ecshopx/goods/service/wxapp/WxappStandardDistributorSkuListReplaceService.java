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

package cn.shopex.ecshopx.goods.service.wxapp;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.cart.salesperson.SalespersonCartDistributorSkuReplaceService;
import cn.shopex.ecshopx.goods.service.distributor.DistributorSupplierPlatformCommercialPolicy;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * standard 云店列表在编排查询后，用 {@code distributor_items} 覆盖门店价（始终）与门店库存（仅独立库存），
 * 再按库存规则合并可售 {@code store}；列表响应不返回 {@code is_total_store}。
 */
@Service
public class WxappStandardDistributorSkuListReplaceService {

	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	private final SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService;
	private final OnlineRuleInventoryService onlineRuleInventoryService;
	private final ItemsRepository itemsRepository;

	public WxappStandardDistributorSkuListReplaceService(
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService,
			OnlineRuleInventoryService onlineRuleInventoryService,
			ItemsRepository itemsRepository) {
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
		this.salespersonCartDistributorSkuReplaceService = salespersonCartDistributorSkuReplaceService;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
		this.itemsRepository = itemsRepository;
	}

	public void applyIfNeeded(long companyId, Map<String, Object> params, List<Map<String, Object>> list) {
		if (list == null || list.isEmpty()) {
			return;
		}
		if (!Boolean.TRUE.equals(params.get("is_can_sale"))) {
			return;
		}
		String productModel = itemsCategoryDistributorIdResolver.resolveProductModel(companyId);
		long distributorId = resolvePrimaryDistributorIdFromParams(params.get("distributor_id"));
		if (distributorId <= 0) {
			return;
		}
		if (!"standard".equals(productModel)) {
			return;
		}
		salespersonCartDistributorSkuReplaceService.apply(companyId, distributorId, list);
		refreshSupplierPlatformListPrice(companyId, list);
		applyStandardStoreInventoryOverlay(companyId, distributorId, list);
	}

	/**
	 * ES {@code restoreSalePriceWhenNoActivityPriceTag} 会用快照价覆盖 {@code price}；供应铺货在 enrichment 后再次跟平台池。
	 */
	public void refreshSupplierPlatformListPriceIfNeeded(long companyId, Map<String, Object> params, List<Map<String, Object>> list) {
		if (list == null || list.isEmpty() || !Boolean.TRUE.equals(params.get("is_can_sale"))) {
			return;
		}
		String productModel = itemsCategoryDistributorIdResolver.resolveProductModel(companyId);
		if (!"standard".equals(productModel)) {
			return;
		}
		if (resolvePrimaryDistributorIdFromParams(params.get("distributor_id")) <= 0) {
			return;
		}
		refreshSupplierPlatformListPrice(companyId, list);
	}

	private void applyStandardStoreInventoryOverlay(long companyId, long distributorId, List<Map<String, Object>> list) {
		// ECX-11188/F-235：列表 store/v_store 按生效规则合并可售（供应商行保持现状）
		List<Long> itemIds = new ArrayList<>();
		Set<Map<String, Object>> supplierRows = new HashSet<>();
		for (Map<String, Object> row : list) {
			long rowItemId = longVal(row.get("item_id"));
			if (rowItemId <= 0L) {
				continue;
			}
			if (longVal(row.get("supplier_id")) > 0L || longVal(row.get("supplier_item_id")) > 0L) {
				supplierRows.add(row);
				continue;
			}
			itemIds.add(rowItemId);
		}
		Map<Long, Integer> merged = onlineRuleInventoryService.mergedSellableBatch(companyId, distributorId, itemIds);
		for (Map<String, Object> row : list) {
			if (supplierRows.contains(row)) {
				continue;
			}
			Integer m = merged.get(longVal(row.get("item_id")));
			if (m == null) {
				continue;
			}
			row.put("store", m);
			row.put("v_store", m != 0 ? 1 : 0);
		}
		// C 端可售库存已走库存规则；旧开关对前端无意义，不落列表响应
		for (Map<String, Object> row : list) {
			row.remove("is_total_store");
		}
	}

	/** ES 快照里门店价可能非 0；供应商铺货 C 端售价 SSOT 为平台池 {@code items.price}。 */
	private void refreshSupplierPlatformListPrice(long companyId, List<Map<String, Object>> list) {
		List<Long> supplierItemIds = new ArrayList<>();
		for (Map<String, Object> row : list) {
			if (!DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(row)) {
				continue;
			}
			long rowItemId = longVal(row.get("item_id"));
			if (rowItemId > 0L) {
				supplierItemIds.add(rowItemId);
			}
		}
		if (supplierItemIds.isEmpty()) {
			return;
		}
		Map<Long, Items> platformByItemId = new HashMap<>();
		for (Items it : itemsRepository.listByCompanyAndItemIds(companyId, supplierItemIds)) {
			if (it.getItemId() != null) {
				platformByItemId.put(it.getItemId().longValue(), it);
			}
		}
		for (Map<String, Object> row : list) {
			if (!DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(row)) {
				continue;
			}
			Items platform = platformByItemId.get(longVal(row.get("item_id")));
			if (platform != null && platform.getPrice() != null && platform.getPrice() > 0) {
				row.put("price", platform.getPrice());
			}
		}
	}

	private static long resolvePrimaryDistributorIdFromParams(Object dist) {
		if (dist instanceof List<?> dl && !dl.isEmpty()) {
			return longVal(dl.get(0));
		}
		return longVal(dist);
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(o.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}