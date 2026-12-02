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
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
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

	public GoodsItemsListPresaleMarkerEnricher(GoodsPresaleConfigRepository goodsPresaleConfigRepository) {
		this.goodsPresaleConfigRepository = goodsPresaleConfigRepository;
	}

	/**
	 * 每行写入 {@code is_presale}；存在有效预售配置时另含 {@code presale_type}、{@code presale_status}
	 *（{@code not_started} / {@code in_progress} / {@code ended}，按订金或全款窗口计算）。
	 */
	public void enrichListRows(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		Set<Long> goodsIds = new HashSet<>();
		for (Map<String, Object> row : rows) {
			long gid = parseGoodsId(row.get("goods_id"));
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
			long gid = parseGoodsId(row.get("goods_id"));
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