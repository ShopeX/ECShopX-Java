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

import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleOverrideService;
import java.util.List;
import java.util.Map;

/**
 * POS/店务 onsale 双池契约（F-236）：{@code store}=门店可售池；{@code offline_warehouse_enabled}=SKU 线下规则是否允许云仓兜底；
 * {@code platform_store}=本路径可买云仓量（门店有货→0；门店无货且规则允许→仓池）。总部展示用 {@code logistics_store}。
 */
public final class OfflineOnsaleStoreSupport {

	private OfflineOnsaleStoreSupport() {
	}

	public static void applyOfflineWarehouseStoreForOnsaleSkuList(
			long companyId,
			long distributorId,
			List<Map<String, Object>> rows,
			InventoryRuleOverrideService inventoryRuleOverrideService) {
		if (companyId <= 0L || distributorId <= 0L || rows == null || rows.isEmpty()) {
			return;
		}
		for (Map<String, Object> row : rows) {
			long itemId = longVal(row.get("item_id"));
			if (itemId <= 0L) {
				row.put("platform_store", 0);
				row.put("offline_warehouse_enabled", false);
				continue;
			}
			EffectiveSource src =
					inventoryRuleOverrideService.getOfflineEffectiveSource(companyId, distributorId, itemId);
			boolean warehouseSellable = src.offlineWarehouseSellable();
			row.put("offline_warehouse_enabled", warehouseSellable);
			int shopStore = Math.max(0, intVal(row.get("store")));
			if (shopStore > 0) {
				row.put("platform_store", 0);
				continue;
			}
			int warehousePool = Math.max(0, intVal(row.get("platform_store")));
			row.put("platform_store", warehouseSellable ? warehousePool : 0);
		}
	}

	private static int intVal(Object o) {
		if (o == null) {
			return 0;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(o.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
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