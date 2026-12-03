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
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import org.springframework.stereotype.Service;

/**
 * 商品保存嵌入预售时的 SPU {@code goods_id} 解析（ECX-10653）。
 *
 * <p>供应商操作员数据在 {@code supplier_items}，平台 SKU 在 {@code items}；与
 * {@link cn.shopex.ecshopx.goods.service.items.ItemsCreateOrchestrator} 供应商创建返回值口径一致。
 */
@Service
public class GoodsPresaleEmbedGoodsIdResolver {

	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;

	public GoodsPresaleEmbedGoodsIdResolver(
			ItemsRepository itemsRepository, SupplierItemsRepository supplierItemsRepository) {
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
	}

	/** 商品 PUT/POST 嵌入预售配置落库前解析 goods_id。 */
	public long resolveForEmbedSave(long companyId, long pathItemId, String operatorType) {
		if ("supplier".equals(operatorType != null ? operatorType.trim() : "")) {
			return resolveSupplierSpuGoodsId(companyId, pathItemId);
		}
		Items platformItem = itemsRepository.findByItemId(pathItemId);
		if (platformItem != null && platformItem.getGoodsId() != null && platformItem.getGoodsId() > 0) {
			return platformItem.getGoodsId();
		}
		return 0L;
	}

	private long resolveSupplierSpuGoodsId(long companyId, long pathItemId) {
		SupplierItems si = supplierItemsRepository.getByItemIdAndCompany(pathItemId, companyId);
		if (si == null) {
			return 0L;
		}
		if (si.getGoodsId() != null && si.getGoodsId() > 0) {
			return si.getGoodsId();
		}
		if (si.getDefaultItemId() != null && si.getDefaultItemId() > 0) {
			return si.getDefaultItemId();
		}
		return si.getItemId() != null ? si.getItemId() : 0L;
	}
}