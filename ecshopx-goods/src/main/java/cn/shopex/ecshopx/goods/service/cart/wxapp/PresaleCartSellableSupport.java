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

	public PresaleCartSellableSupport(GoodsPresaleStatusPort goodsPresaleStatusPort, ItemsRepository itemsRepository) {
		this.goodsPresaleStatusPort = goodsPresaleStatusPort;
		this.itemsRepository = itemsRepository;
	}

	/**
	 * @return 仅包含「进行中预售」SKU 的 {@code item_id → presale_stock}；非预售 SKU 不出现
	 */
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
			int stock = row.getPresaleStock() == null ? 0 : row.getPresaleStock();
			out.put(row.getItemId(), stock);
		}
		return out;
	}
}