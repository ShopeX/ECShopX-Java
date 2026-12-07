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

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 解析 {@code goods_presale_config} 落库用的 {@code goods_id}（ECX-10653 / F-100）。
 *
 * <p>与 {@link cn.shopex.ecshopx.goods.service.items.GoodsItemsListPresaleMarkerEnricher} 候选顺序一致：
 * 商城行 {@code goods_id} 与供应商池/平台池不一致时，经 {@code supplier_item_id}、{@code main_item_id} 桥接。
 */
@Service
public class GoodsPresaleConfigGoodsIdResolver {

	private final GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;

	public GoodsPresaleConfigGoodsIdResolver(
			GoodsPresaleConfigRepository goodsPresaleConfigRepository,
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository) {
		this.goodsPresaleConfigRepository = goodsPresaleConfigRepository;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
	}

	/** 单行：返回命中的有效预售配置对应的 goods_id；无配置返回 0。 */
	public long resolveActiveConfigGoodsId(long companyId, Map<String, Object> row) {
		List<Long> candidates = lookupCandidates(companyId, List.of(row)).get(0);
		GoodsPresaleConfig cfg = resolveFirstActiveConfig(companyId, candidates);
		return cfg == null || cfg.getGoodsId() == null ? 0L : cfg.getGoodsId();
	}

	/** 批量：每行候选 goods_id 列表（与列表预售标识 enrich 共用）。 */
	public List<List<Long>> lookupCandidates(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		Map<Long, Long> platformGoodsByMainItemId = resolvePlatformGoodsIdsByMainItemId(companyId, rows);
		Map<Long, SupplierItems> supplierSkuById = resolveSupplierSkusBySupplierItemId(companyId, rows);
		List<List<Long>> out = new ArrayList<>(rows.size());
		for (Map<String, Object> row : rows) {
			out.add(presaleLookupCandidates(row, platformGoodsByMainItemId, supplierSkuById));
		}
		return out;
	}

	/** 批量加载候选 ID 上的有效预售配置。 */
	public Map<Long, GoodsPresaleConfig> loadActiveConfigsByGoodsId(long companyId, Set<Long> goodsIds) {
		if (goodsIds == null || goodsIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, GoodsPresaleConfig> byGoods = new HashMap<>();
		for (GoodsPresaleConfig c : goodsPresaleConfigRepository.findActivePresaleConfigs(companyId, goodsIds)) {
			if (c.getGoodsId() != null) {
				byGoods.put(c.getGoodsId(), c);
			}
		}
		return byGoods;
	}

	public GoodsPresaleConfig resolveFirstActiveConfig(long companyId, List<Long> candidates) {
		if (candidates == null || candidates.isEmpty()) {
			return null;
		}
		Set<Long> ids = new HashSet<>(candidates);
		Map<Long, GoodsPresaleConfig> byGoods = loadActiveConfigsByGoodsId(companyId, ids);
		return resolveConfig(candidates, byGoods);
	}

	public static GoodsPresaleConfig resolveConfig(List<Long> candidates, Map<Long, GoodsPresaleConfig> byGoods) {
		if (candidates == null || candidates.isEmpty() || byGoods == null || byGoods.isEmpty()) {
			return null;
		}
		for (Long id : candidates) {
			GoodsPresaleConfig cfg = byGoods.get(id);
			if (cfg != null) {
				return cfg;
			}
		}
		return null;
	}

	static List<Long> presaleLookupCandidates(
			Map<String, Object> row, Map<Long, Long> platformGoodsByMainItemId, Map<Long, SupplierItems> supplierSkuById) {
		LinkedHashSet<Long> ordered = new LinkedHashSet<>();
		addPositive(ordered, parseId(row.get("goods_id")));
		addPositive(ordered, parseId(row.get("item_id")));
		long supplierItemId = parseId(row.get("supplier_item_id"));
		if (supplierItemId > 0) {
			SupplierItems supplierSku = supplierSkuById != null ? supplierSkuById.get(supplierItemId) : null;
			if (supplierSku != null) {
				addPositive(ordered, supplierSku.getGoodsId());
				addPositive(ordered, supplierSku.getItemId());
			} else {
				addPositive(ordered, supplierItemId);
			}
		}
		long mainItemId = parseId(row.get("main_item_id"));
		if (mainItemId > 0) {
			Long platformGoodsId = platformGoodsByMainItemId.get(mainItemId);
			if (platformGoodsId != null && platformGoodsId > 0) {
				addPositive(ordered, platformGoodsId);
			}
		}
		addPositive(ordered, parseId(row.get("default_item_id")));
		return List.copyOf(ordered);
	}

	private Map<Long, Long> resolvePlatformGoodsIdsByMainItemId(long companyId, List<Map<String, Object>> rows) {
		List<Long> mainItemIds = new ArrayList<>();
		for (Map<String, Object> row : rows) {
			long mainItemId = parseId(row.get("main_item_id"));
			if (mainItemId > 0) {
				mainItemIds.add(mainItemId);
			}
		}
		if (mainItemIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, Long> out = new HashMap<>();
		for (Items it : itemsRepository.listByCompanyAndItemIds(companyId, mainItemIds)) {
			if (it.getItemId() != null
					&& it.getItemId() > 0
					&& it.getGoodsId() != null
					&& it.getGoodsId() > 0) {
				out.put(it.getItemId(), it.getGoodsId());
			}
		}
		return out;
	}

	private Map<Long, SupplierItems> resolveSupplierSkusBySupplierItemId(long companyId, List<Map<String, Object>> rows) {
		List<Long> supplierSkuIds = new ArrayList<>();
		for (Map<String, Object> row : rows) {
			long id = parseId(row.get("supplier_item_id"));
			if (id > 0) {
				supplierSkuIds.add(id);
			}
		}
		if (supplierSkuIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, SupplierItems> out = new HashMap<>();
		for (SupplierItems row : supplierItemsRepository.listByCompanyAndItemIds(companyId, supplierSkuIds)) {
			if (row.getItemId() != null && row.getItemId() > 0) {
				out.put(row.getItemId(), row);
			}
		}
		return out;
	}

	private static void addPositive(Set<Long> target, long id) {
		if (id > 0) {
			target.add(id);
		}
	}

	static long parseId(Object g) {
		if (g instanceof Number n && n.longValue() > 0) {
			return n.longValue();
		}
		if (g instanceof String s && s.matches("\\d+")) {
			return Long.parseLong(s);
		}
		return 0L;
	}
}