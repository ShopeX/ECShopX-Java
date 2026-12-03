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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/** 管理端商品/SKU 列表行预售标识（F-100/F-211，ECX-10653）。 */
@Service
public class GoodsItemsListPresaleMarkerEnricher {

	private final GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	private final ItemsRepository itemsRepository;

	public GoodsItemsListPresaleMarkerEnricher(
			GoodsPresaleConfigRepository goodsPresaleConfigRepository, ItemsRepository itemsRepository) {
		this.goodsPresaleConfigRepository = goodsPresaleConfigRepository;
		this.itemsRepository = itemsRepository;
	}

	/**
	 * 每行写入 {@code is_presale}；存在有效预售配置时另含 {@code presale_type}、{@code presale_status}
	 *（{@code not_started} / {@code in_progress} / {@code ended}，按订金或全款窗口计算）。
	 *
	 * <p>供应商池（{@code operate_source=supplier}）行上 {@code goods_id} 可能为供应商侧 SPU；存在已同步的
	 * {@code main_item_id} 时，按平台池 {@code items.goods_id} 解析预售配置，与 {@code item_source=platform} 列表一致。
	 */
	public void enrichListRows(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		Map<Long, Long> platformGoodsByMainItemId = resolvePlatformGoodsIdsByMainItemId(companyId, rows);
		Set<Long> goodsIds = new HashSet<>();
		Map<Map<String, Object>, Long> lookupGoodsIdByRow = new HashMap<>();
		for (Map<String, Object> row : rows) {
			long gid = resolvePresaleLookupGoodsId(row, platformGoodsByMainItemId);
			lookupGoodsIdByRow.put(row, gid);
			if (gid > 0) {
				goodsIds.add(gid);
			}
		}
		Map<Long, GoodsPresaleConfig> byGoods = new HashMap<>();
		if (!goodsIds.isEmpty()) {
			for (GoodsPresaleConfig c : goodsPresaleConfigRepository.findActivePresaleConfigs(companyId, goodsIds)) {
				byGoods.put(c.getGoodsId(), c);
			}
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		for (Map<String, Object> row : rows) {
			long gid = lookupGoodsIdByRow.getOrDefault(row, 0L);
			GoodsPresaleConfig cfg = byGoods.get(gid);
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

	private Map<Long, Long> resolvePlatformGoodsIdsByMainItemId(long companyId, List<Map<String, Object>> rows) {
		List<Long> mainItemIds = new ArrayList<>();
		for (Map<String, Object> row : rows) {
			long mainItemId = parseGoodsId(row.get("main_item_id"));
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

	private static long resolvePresaleLookupGoodsId(Map<String, Object> row, Map<Long, Long> platformGoodsByMainItemId) {
		long mainItemId = parseGoodsId(row.get("main_item_id"));
		if (mainItemId > 0) {
			Long platformGoodsId = platformGoodsByMainItemId.get(mainItemId);
			if (platformGoodsId != null && platformGoodsId > 0) {
				return platformGoodsId;
			}
		}
		return parseGoodsId(row.get("goods_id"));
	}

	private static long parseGoodsId(Object g) {
		if (g instanceof Number n && n.longValue() > 0) {
			return n.longValue();
		}
		if (g instanceof String s && s.matches("\\d+")) {
			return Long.parseLong(s);
		}
		return 0L;
	}
}