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

package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import org.springframework.stereotype.Component;

/**
 * 进行中预售可售库存：以 {@code items.presale_stock} 为主；供应商 SKU 在平台未同步时回落
 * {@code supplier_items.presale_stock}（与 {@link GoodsPresaleDisplayService} / 后管一致）。
 */
@Component
public class PresaleSkuStockResolver {

	private final SupplierItemsRepository supplierItemsRepository;

	public PresaleSkuStockResolver(SupplierItemsRepository supplierItemsRepository) {
		this.supplierItemsRepository = supplierItemsRepository;
	}

	public int resolve(long companyId, Items sku) {
		if (sku == null) {
			return 0;
		}
		Integer platformStock = sku.getPresaleStock();
		int fromPlatform = platformStock == null ? 0 : platformStock;
		Integer supplierItemId = sku.getSupplierItemId();
		if (supplierItemId == null || supplierItemId <= 0) {
			return fromPlatform;
		}
		SupplierItems supplierSku =
				supplierItemsRepository.getByItemIdAndCompany(supplierItemId.longValue(), companyId);
		if (supplierSku == null || supplierSku.getPresaleStock() == null) {
			return fromPlatform;
		}
		if (platformStock == null) {
			return supplierSku.getPresaleStock();
		}
		return fromPlatform;
	}

	/** 与 {@link #resolve} 同池的预售冻结库存。 */
	public int resolveFrozen(long companyId, Items sku) {
		if (sku == null) {
			return 0;
		}
		Integer platformStock = sku.getPresaleStock();
		int frozen = sku.getPresaleStockFrozen() == null ? 0 : sku.getPresaleStockFrozen();
		Integer supplierItemId = sku.getSupplierItemId();
		if (supplierItemId == null || supplierItemId <= 0) {
			return frozen;
		}
		SupplierItems supplierSku =
				supplierItemsRepository.getByItemIdAndCompany(supplierItemId.longValue(), companyId);
		if (supplierSku == null || supplierSku.getPresaleStock() == null) {
			return frozen;
		}
		if (platformStock == null) {
			return supplierSku.getPresaleStockFrozen() == null ? 0 : supplierSku.getPresaleStockFrozen();
		}
		return frozen;
	}

	/** 预售可用库存 = 账面 − 对应冻结。 */
	public int resolveAvailable(long companyId, Items sku) {
		if (sku == null) {
			return 0;
		}
		Integer platformStock = sku.getPresaleStock();
		int fromPlatform = platformStock == null ? 0 : platformStock;
		int frozen = sku.getPresaleStockFrozen() == null ? 0 : sku.getPresaleStockFrozen();
		Integer supplierItemId = sku.getSupplierItemId();
		if (supplierItemId == null || supplierItemId <= 0) {
			return Math.max(0, fromPlatform - frozen);
		}
		SupplierItems supplierSku =
				supplierItemsRepository.getByItemIdAndCompany(supplierItemId.longValue(), companyId);
		if (supplierSku == null || supplierSku.getPresaleStock() == null) {
			return Math.max(0, fromPlatform - frozen);
		}
		if (platformStock == null) {
			int supplierFrozen =
					supplierSku.getPresaleStockFrozen() == null ? 0 : supplierSku.getPresaleStockFrozen();
			return Math.max(0, supplierSku.getPresaleStock() - supplierFrozen);
		}
		return Math.max(0, fromPlatform - frozen);
	}
}