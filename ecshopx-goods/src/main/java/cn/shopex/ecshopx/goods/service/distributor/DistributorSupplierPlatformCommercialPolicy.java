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

package cn.shopex.ecshopx.goods.service.distributor;

import cn.shopex.ecshopx.goods.domain.Items;
import java.util.Map;

/**
 * B2C {@code standard}：供应商铺货 SKU 的门店售价/库存以平台池 {@code items} 为准，
 * 不读取 {@code distributor_items} 价存快照（铺货行价存约定为 0）。
 */
public final class DistributorSupplierPlatformCommercialPolicy {

	private DistributorSupplierPlatformCommercialPolicy() {}

	public static boolean isSupplierPlatformSku(Items item) {
		if (item == null) {
			return false;
		}
		Integer supplierId = item.getSupplierId();
		if (supplierId != null && supplierId > 0) {
			return true;
		}
		Integer supplierItemId = item.getSupplierItemId();
		return supplierItemId != null && supplierItemId > 0;
	}

	public static boolean isSupplierPlatformSku(Map<String, Object> row) {
		if (row == null || row.isEmpty()) {
			return false;
		}
		return longVal(row.get("supplier_id")) > 0L || longVal(row.get("supplier_item_id")) > 0L;
	}

	/** 是否跳过用 {@code distributor_items} 覆盖响应中的 {@code price}/{@code store}。 */
	public static boolean skipDistributorCommercialOverlay(Items platformSku) {
		return isSupplierPlatformSku(platformSku);
	}

	public static boolean skipDistributorCommercialOverlay(Map<String, Object> skuCtx) {
		return isSupplierPlatformSku(skuCtx);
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