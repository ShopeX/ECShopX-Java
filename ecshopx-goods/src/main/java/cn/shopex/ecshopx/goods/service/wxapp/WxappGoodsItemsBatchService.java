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

package cn.shopex.ecshopx.goods.service.wxapp;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.ItemsListMultiLangApplier;
import cn.shopex.ecshopx.goods.service.cart.salesperson.SalespersonCartDistributorSkuReplaceService;
import cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 批量获取商品基本信息（图片、ID、名称、价格），对齐 ecshopx-api-open {@code Items@getBatchItems}。
 */
@Service
public class WxappGoodsItemsBatchService {

	private final ItemsRepository itemsRepository;
	private final ItemsListMultiLangApplier itemsListMultiLangApplier;
	private final WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	private final SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService;
	private final GoodsExtConfigService goodsExtConfigService;

	public WxappGoodsItemsBatchService(
			ItemsRepository itemsRepository,
			ItemsListMultiLangApplier itemsListMultiLangApplier,
			WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService) {
		this(
				itemsRepository,
				itemsListMultiLangApplier,
				wxappGoodsPresaleEnricher,
				itemsCategoryDistributorIdResolver,
				salespersonCartDistributorSkuReplaceService,
				null);
	}

	@Autowired
	public WxappGoodsItemsBatchService(
			ItemsRepository itemsRepository,
			ItemsListMultiLangApplier itemsListMultiLangApplier,
			WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			SalespersonCartDistributorSkuReplaceService salespersonCartDistributorSkuReplaceService,
			GoodsExtConfigService goodsExtConfigService) {
		this.itemsRepository = itemsRepository;
		this.itemsListMultiLangApplier = itemsListMultiLangApplier;
		this.wxappGoodsPresaleEnricher = wxappGoodsPresaleEnricher;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
		this.salespersonCartDistributorSkuReplaceService = salespersonCartDistributorSkuReplaceService;
		this.goodsExtConfigService = goodsExtConfigService;
	}

	public List<Map<String, Object>> execute(long companyId, String itemIdsStr, String countryCode, long distributorId) {
		if (!StringUtils.hasText(itemIdsStr)) {
			return List.of();
		}
		List<Long> itemIds = parseItemIds(itemIdsStr);
		if (itemIds.isEmpty()) {
			return List.of();
		}
		List<Items> loaded = itemsRepository.listByCompanyAndItemIdsPreservingOrder(companyId, itemIds);
		List<Map<String, Object>> rows = new ArrayList<>(loaded.size());
		for (Items it : loaded) {
			rows.add(toBatchRow(it));
		}
		if (goodsExtConfigService != null) {
			goodsExtConfigService.enrichListUrlKeys(companyId, rows);
		}
		itemsListMultiLangApplier.applyToRows(companyId, countryCode, rows);
		for (Map<String, Object> row : rows) {
			Object name = row.get("item_name");
			if (name != null) {
				row.put("itemName", name);
			}
		}
		applyDistributorSalePriceIfNeeded(companyId, distributorId, rows);
		if (!rows.isEmpty()) {
			wxappGoodsPresaleEnricher.enrichListRows(companyId, rows);
		}
		return rows;
	}

	/** standard 云店且 distributor_id&gt;0 时，用门店销售价覆盖 {@code price}（与列表/购物车一致），响应仍保持 5 键。 */
	private void applyDistributorSalePriceIfNeeded(long companyId, long distributorId, List<Map<String, Object>> rows) {
		if (distributorId <= 0L || rows == null || rows.isEmpty()) {
			return;
		}
		if (!"standard".equals(itemsCategoryDistributorIdResolver.resolveProductModel(companyId))) {
			return;
		}
		salespersonCartDistributorSkuReplaceService.apply(companyId, distributorId, rows);
		for (Map<String, Object> row : rows) {
			row.keySet().removeIf(key -> !BATCH_RESPONSE_KEYS.contains(key));
		}
	}

	private static final Set<String> BATCH_RESPONSE_KEYS =
			Set.of("item_id", "item_name", "itemName", "price", "pics", "url_key");

	private static Map<String, Object> toBatchRow(Items it) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("item_id", it.getItemId());
		if (it.getGoodsId() != null && it.getGoodsId() > 0) {
			m.put("goods_id", it.getGoodsId());
		}
		if (it.getSupplierId() != null && it.getSupplierId() > 0) {
			m.put("supplier_id", it.getSupplierId());
		}
		m.put("item_name", it.getItemName());
		m.put("itemName", it.getItemName());
		m.put("price", it.getPrice() != null ? it.getPrice() : 0);
		m.put("pics", GoodsItemsListRowMapper.resolvePicsForListRow(it.getPics()));
		return m;
	}

	/** 对齐 PHP {@code array_filter(array_map('intval', explode(',', $itemIdsStr)))}。 */
	static List<Long> parseItemIds(String itemIdsStr) {
		List<Long> out = new ArrayList<>();
		Set<Long> seen = new LinkedHashSet<>();
		for (String part : itemIdsStr.split(",")) {
			String t = part.trim();
			if (!StringUtils.hasText(t)) {
				continue;
			}
			long v = phpIntval(t);
			if (v > 0L && seen.add(v)) {
				out.add(v);
			}
		}
		return out;
	}

	private static long phpIntval(String raw) {
		try {
			return Long.parseLong(raw);
		} catch (NumberFormatException e) {
			try {
				return (long) Double.parseDouble(raw);
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
	}
}