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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 预售结束处理：解析受影响的供应商 SKU {@code item_id} 集合。
 *
 * <p>{@code goods_presale_config.goods_id} 可能是供应商 SPU 键，也可能是已同步平台的 {@code items.goods_id}，
 * 需经 {@code supplier_items} 三列匹配 + {@code items.supplier_item_id} 桥接后，再按 SPU 展开全部 SKU。
 */
@Service
public class GoodsPresaleSupplierEndTargetResolver {

	private final SupplierItemsRepository supplierItemsRepository;
	private final ItemsRepository itemsRepository;

	public GoodsPresaleSupplierEndTargetResolver(
			SupplierItemsRepository supplierItemsRepository, ItemsRepository itemsRepository) {
		this.supplierItemsRepository = supplierItemsRepository;
		this.itemsRepository = itemsRepository;
	}

	public List<Long> resolveSupplierItemIds(long companyId, long configGoodsId) {
		if (companyId <= 0L || configGoodsId <= 0L) {
			return List.of();
		}
		LinkedHashSet<Long> seeds = new LinkedHashSet<>();
		for (SupplierItems row : supplierItemsRepository.listByCompanyAndPresaleProductKey(companyId, configGoodsId)) {
			if (row.getItemId() != null && row.getItemId() > 0) {
				seeds.add(row.getItemId());
			}
		}
		for (Items platform : itemsRepository.listByCompanyIdAndGoodsId(companyId, configGoodsId, false)) {
			if (platform.getSupplierItemId() != null && platform.getSupplierItemId() > 0) {
				seeds.add(platform.getSupplierItemId().longValue());
			}
		}
		LinkedHashSet<Long> expanded = new LinkedHashSet<>();
		for (Long supplierItemId : seeds) {
			expandSupplierSpu(companyId, supplierItemId, expanded);
		}
		return new ArrayList<>(expanded);
	}

	private void expandSupplierSpu(long companyId, long supplierItemId, Set<Long> out) {
		if (supplierItemId <= 0L || out.contains(supplierItemId)) {
			return;
		}
		SupplierItems anchor = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		if (anchor == null) {
			out.add(supplierItemId);
			return;
		}
		out.add(supplierItemId);
		long goodsId = anchor.getGoodsId() != null ? anchor.getGoodsId() : 0L;
		if (goodsId > 0L) {
			for (SupplierItems row : supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId)) {
				if (row.getItemId() != null && row.getItemId() > 0) {
					out.add(row.getItemId());
				}
			}
			return;
		}
		long defaultItemId = anchor.getDefaultItemId() != null ? anchor.getDefaultItemId() : 0L;
		if (defaultItemId > 0L) {
			for (SupplierItems row : supplierItemsRepository.listByDefaultItemIdAndCompany(defaultItemId, companyId)) {
				if (row.getItemId() != null && row.getItemId() > 0) {
					out.add(row.getItemId());
				}
			}
		}
	}
}