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

package cn.shopex.ecshopx.goods.search.index;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * ES 索引 SKU 有效库存：对齐详情可售口径（忽略 {@code is_market}）。
 *
 * <ul>
 *   <li>standard：线上规则 {@code warehouse + store} 合并可售（账面 − 冻结）
 *   <li>供应商：本地可用 + 供应商可用，按索引文档门店配送能力合成
 *   <li>其余：本地可用 = 账面 − 冻结
 * </ul>
 */
@Component
public class SearchIndexSkuDisplayStoreResolver {

	private final ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;
	private final OnlineRuleInventoryService onlineRuleInventoryService;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	public SearchIndexSkuDisplayStoreResolver(
			ItemLogisticsStoreEnricher itemLogisticsStoreEnricher,
			OnlineRuleInventoryService onlineRuleInventoryService,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver) {
		this.itemLogisticsStoreEnricher = itemLogisticsStoreEnricher;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
	}

	/**
	 * @param localStore 索引上下文已解析的本地店存账面（总店 items.store / 门店 distributor_items.store）
	 */
	public long resolve(long companyId, long documentDistributorId, Items item, long localStore) {
		long frozen = item != null && item.getStoreFrozen() != null ? item.getStoreFrozen().longValue() : 0L;
		return resolve(companyId, documentDistributorId, item, localStore, frozen);
	}

	/**
	 * @param localStore 本地店存账面
	 * @param localFrozen 与 {@code localStore} 同一池的冻结数量
	 */
	public long resolve(
			long companyId, long documentDistributorId, Items item, long localStore, long localFrozen) {
		long localAvailable = available(localStore, localFrozen);
		if (item == null) {
			return localAvailable;
		}
		boolean supplier = isSupplier(item);
		boolean standard = itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId);
		if (standard) {
			long itemId = item.getItemId() != null ? item.getItemId() : 0L;
			if (itemId <= 0L) {
				return localAvailable;
			}
			return onlineRuleInventoryService.mergedSellable(
					onlineRuleInventoryService.effectiveSource(companyId, documentDistributorId, itemId),
					companyId,
					documentDistributorId,
					itemId);
		}
		if (supplier) {
			int logistics = itemLogisticsStoreEnricher.resolveLogisticsAvailable(companyId, item);
			long capDistributorId =
					documentDistributorId > 0L
							? documentDistributorId
							: (item.getDistributorId() != null ? Math.max(0L, item.getDistributorId()) : 0L);
			return itemLogisticsStoreEnricher.combineEffectiveStore(
					companyId,
					capDistributorId,
					(int) Math.min(localAvailable, Integer.MAX_VALUE),
					logistics);
		}
		return localAvailable;
	}

	/** 批量解析：standard 走 {@link OnlineRuleInventoryService#mergedSellableBatch}。 */
	public Map<Long, Long> resolveAll(
			long companyId, long documentDistributorId, List<Items> skuRows, Map<Long, Long> localStoreByItemId) {
		return resolveAll(companyId, documentDistributorId, skuRows, localStoreByItemId, Map.of());
	}

	/** 批量解析：非规则路径按本地账面减对应冻结；供应商再合成供应商可用库存。 */
	public Map<Long, Long> resolveAll(
			long companyId,
			long documentDistributorId,
			List<Items> skuRows,
			Map<Long, Long> localStoreByItemId,
			Map<Long, Long> localFrozenByItemId) {
		Map<Long, Long> out = new HashMap<>();
		if (skuRows == null || skuRows.isEmpty()) {
			return out;
		}
		boolean standard = itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId);
		List<Long> itemIds =
				skuRows.stream()
						.filter(i -> i.getItemId() != null && i.getItemId() > 0)
						.map(Items::getItemId)
						.toList();
		Map<Long, Integer> merged = Map.of();
		if (standard && !itemIds.isEmpty()) {
			merged = onlineRuleInventoryService.mergedSellableBatch(companyId, documentDistributorId, itemIds);
		}
		Map<Long, Long> frozenByItemId = localFrozenByItemId != null ? localFrozenByItemId : Map.of();
		for (Items item : skuRows) {
			if (item.getItemId() == null) {
				continue;
			}
			long itemId = item.getItemId();
			long local = localStoreByItemId.getOrDefault(itemId, 0L);
			if (standard && merged.containsKey(itemId)) {
				out.put(itemId, merged.get(itemId).longValue());
			} else {
				long frozen =
						frozenByItemId.containsKey(itemId)
								? frozenByItemId.get(itemId)
								: (item.getStoreFrozen() != null ? item.getStoreFrozen().longValue() : 0L);
				out.put(itemId, resolve(companyId, documentDistributorId, item, local, frozen));
			}
		}
		return out;
	}

	private static long available(long book, long frozen) {
		return Math.max(0L, Math.max(book, 0L) - Math.max(frozen, 0L));
	}

	private static boolean isSupplier(Items item) {
		if (item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
			return true;
		}
		return item.getSupplierId() != null && item.getSupplierId() > 0;
	}
}
