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

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.cart.salesperson.SalespersonCartDistributorSkuReplaceService;
import cn.shopex.ecshopx.goods.service.distributor.DistributorSupplierPlatformCommercialPolicy;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

	public WxappStandardDistributorSkuListReplaceService(
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService,
			OnlineRuleInventoryService onlineRuleInventoryService) {
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
		this.salespersonCartDistributorSkuReplaceService = salespersonCartDistributorSkuReplaceService;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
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
		// 门店售价已由门店商品关联记录提供。
		applyStandardStoreInventoryOverlay(companyId, distributorId, list);
	}

	/**
	 * ES enrichment 后恢复供应商门店售价，保留规则库存及活动价格。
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
		List<Map<String, Object>> priceRows = list.stream()
				.filter(DistributorSupplierPlatformCommercialPolicy::isSupplierPlatformSku)
				.<Map<String, Object>>map(HashMap::new)
				.toList();
		salespersonCartDistributorSkuReplaceService.apply(
				companyId, resolvePrimaryDistributorIdFromParams(params.get("distributor_id")), priceRows);
		Map<Long, Object> prices = new HashMap<>();
		for (Map<String, Object> row : priceRows) {
			prices.put(longVal(row.get("item_id")), row.get("price"));
		}
		for (Map<String, Object> row : list) {
			Object price = prices.get(longVal(row.get("item_id")));
			if (price != null && longVal(row.get("activity_price")) <= 0L) {
				row.put("price", price);
			}
		}
	}

	private void applyStandardStoreInventoryOverlay(long companyId, long distributorId, List<Map<String, Object>> list) {
		// ECX-11188/F-235：列表 store/v_store 按生效规则合并可售
		List<Long> itemIds = new ArrayList<>();
		for (Map<String, Object> row : list) {
			long rowItemId = longVal(row.get("item_id"));
			if (rowItemId <= 0L) {
				continue;
			}
			itemIds.add(rowItemId);
		}
		Map<Long, Integer> book = onlineRuleInventoryService.mergedBookBatch(companyId, distributorId, itemIds);
		Map<Long, Integer> frozen = onlineRuleInventoryService.mergedFrozenBatch(companyId, distributorId, itemIds);
		Map<Long, Integer> sellable = onlineRuleInventoryService.mergedSellableBatch(companyId, distributorId, itemIds);
		for (Map<String, Object> row : list) {
			long itemId = longVal(row.get("item_id"));
			Integer bookStore = book.get(itemId);
			if (bookStore != null) {
				row.put("store", bookStore);
			}
			Integer frozenStore = frozen.get(itemId);
			if (frozenStore != null) {
				row.put("store_frozen", frozenStore);
			}
			Integer available = sellable.get(itemId);
			if (available != null) {
				row.put("v_store", available != 0 ? 1 : 0);
			}
		}
		// C 端可售库存已走库存规则；旧开关对前端无意义，不落列表响应
		for (Map<String, Object> row : list) {
			row.remove("is_total_store");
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