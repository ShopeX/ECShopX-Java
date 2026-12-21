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

package cn.shopex.ecshopx.goods.service.cart.wxapp;

import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.presale.PresaleSkuStockResolver;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * 购物车/结算：进行中预售 SKU 的可售库存口径（单扣 {@code items.presale_stock}，不走门店/规则池）。
 */
@Component
public class PresaleCartSellableSupport {

	private final GoodsPresaleStatusPort goodsPresaleStatusPort;
	private final ItemsRepository itemsRepository;
	private final PresaleSkuStockResolver presaleSkuStockResolver;

	public PresaleCartSellableSupport(
			GoodsPresaleStatusPort goodsPresaleStatusPort,
			ItemsRepository itemsRepository,
			PresaleSkuStockResolver presaleSkuStockResolver) {
		this.goodsPresaleStatusPort = goodsPresaleStatusPort;
		this.itemsRepository = itemsRepository;
		this.presaleSkuStockResolver = presaleSkuStockResolver;
	}

	/**
	 * 结算/列表：进行中预售行写入 {@code is_presale}、{@code presale_stock}，checkout 时同步展示库存避免被门店池覆盖。
	 *
	 * @return 本批进行中预售 SKU 的 {@code item_id → presale_stock}
	 */
	public Map<Long, Integer> stampPresaleOnCartLines(
			long companyId, List<Map<String, Object>> lines, boolean checkout) {
		if (lines == null || lines.isEmpty()) {
			return Map.of();
		}
		List<Long> itemIds = new ArrayList<>();
		for (Map<String, Object> line : lines) {
			if (line == null) {
				continue;
			}
			long itemId = longVal(line.get("item_id"));
			if (itemId > 0L) {
				itemIds.add(itemId);
			}
		}
		Map<Long, Integer> presaleSellable = activePresaleSellableByItemId(companyId, itemIds);
		if (presaleSellable.isEmpty()) {
			return presaleSellable;
		}
		for (Map<String, Object> line : lines) {
			if (line == null) {
				continue;
			}
			long itemId = longVal(line.get("item_id"));
			Integer stock = presaleSellable.get(itemId);
			if (stock == null) {
				continue;
			}
			line.put("is_presale", Boolean.TRUE);
			// 可买判断用可用预售库存；展示 presale_stock / store 仍写预售账面
			int book = stock;
			Items sku = itemsRepository.getByItemIdAndCompany(itemId, companyId);
			if (sku != null) {
				book = presaleSkuStockResolver.resolve(companyId, sku);
			}
			line.put("presale_stock", book);
			line.put("store", book);
			line.put("logistics_store", book);
		}
		return presaleSellable;
	}

	/** @return 仅包含「进行中预售」SKU 的 {@code item_id → presale_stock}；非预售 SKU 不出现 */
	public Map<Long, Integer> activePresaleSellableByItemId(long companyId, Collection<Long> itemIds) {
		if (companyId <= 0L || itemIds == null || itemIds.isEmpty()) {
			return Map.of();
		}
		Set<Long> active = goodsPresaleStatusPort.activePresaleItemIds(companyId, itemIds);
		if (active.isEmpty()) {
			return Map.of();
		}
		List<Items> rows = itemsRepository.listByCompanyAndItemIds(companyId, active);
		Map<Long, Integer> out = new LinkedHashMap<>();
		for (Items row : rows) {
			if (row.getItemId() == null) {
				continue;
			}
			int stock = presaleSkuStockResolver.resolveAvailable(companyId, row);
			out.put(row.getItemId(), stock);
		}
		return out;
	}

	private static long longVal(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}