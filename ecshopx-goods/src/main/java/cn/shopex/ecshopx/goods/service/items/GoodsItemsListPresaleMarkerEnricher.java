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

/** 管理端商品/SKU 列表行预售标识（F-100/F-211，ECX-10653）。 */
@Service
public class GoodsItemsListPresaleMarkerEnricher {

	private final GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;

	public GoodsItemsListPresaleMarkerEnricher(
			GoodsPresaleConfigRepository goodsPresaleConfigRepository,
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository) {
		this.goodsPresaleConfigRepository = goodsPresaleConfigRepository;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
	}

	/**
	 * 每行写入 {@code is_presale}；存在有效预售配置时另含 {@code presale_type}、{@code presale_status}
	 *（{@code not_started} / {@code in_progress} / {@code ended}，按订金或全款窗口计算）。
	 *
	 * <p>解析 {@code goods_presale_config} 的候选 ID 与 {@link GoodsPresaleAdminDetailEnricher} 一致：
	 * 行内 {@code goods_id} → {@code item_id} → 关联供应商 SKU（{@code supplier_item_id} 的 goods_id/item_id）→
	 * 已同步平台 {@code items.goods_id}（{@code main_item_id}）→ {@code default_item_id}。
	 */
	public void enrichListRows(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		Map<Long, Long> platformGoodsByMainItemId = resolvePlatformGoodsIdsByMainItemId(companyId, rows);
		Map<Long, SupplierItems> supplierSkuById = resolveSupplierSkusBySupplierItemId(companyId, rows);
		Set<Long> allCandidates = new HashSet<>();
		List<List<Long>> candidatesByRow = new ArrayList<>(rows.size());
		for (Map<String, Object> row : rows) {
			List<Long> candidates = presaleLookupCandidates(row, platformGoodsByMainItemId, supplierSkuById);
			candidatesByRow.add(candidates);
			allCandidates.addAll(candidates);
		}
		Map<Long, GoodsPresaleConfig> byGoods = new HashMap<>();
		if (!allCandidates.isEmpty()) {
			for (GoodsPresaleConfig c : goodsPresaleConfigRepository.findActivePresaleConfigs(companyId, allCandidates)) {
				byGoods.put(c.getGoodsId(), c);
			}
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		for (int i = 0; i < rows.size(); i++) {
			Map<String, Object> row = rows.get(i);
			GoodsPresaleConfig cfg = resolveConfig(candidatesByRow.get(i), byGoods);
			if (cfg == null) {
				row.put("is_presale", false);
				continue;
			}
			boolean deposit = "deposit".equals(cfg.getPresaleType());
			Integer ws = deposit ? cfg.getDepositStart() : cfg.getFullStart();
			Integer we = deposit ? cfg.getDepositEnd() : cfg.getFullEnd();
			long wsl = ws == null ? 0L : ws.longValue();
			long wel = we == null ? Long.MAX_VALUE : we.longValue();
			row.put("is_presale", true);
			row.put("presale_type", cfg.getPresaleType());
			row.put("presale_status", now < wsl ? "not_started" : (now > wel ? "ended" : "in_progress"));
		}
	}

	private static GoodsPresaleConfig resolveConfig(List<Long> candidates, Map<Long, GoodsPresaleConfig> byGoods) {
		if (candidates == null || candidates.isEmpty()) {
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

	private static List<Long> presaleLookupCandidates(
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

	private static void addPositive(Set<Long> target, long id) {
		if (id > 0) {
			target.add(id);
		}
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

	private static long parseId(Object g) {
		if (g instanceof Number n && n.longValue() > 0) {
			return n.longValue();
		}
		if (g instanceof String s && s.matches("\\d+")) {
			return Long.parseLong(s);
		}
		return 0L;
	}
}