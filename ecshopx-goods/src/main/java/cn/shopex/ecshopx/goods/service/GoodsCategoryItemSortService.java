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

package cn.shopex.ecshopx.goods.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsCategoryItemSort;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsCategory;
import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.repository.GoodsCategoryItemSortRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 三级销售分类自定义商品排序（以 SPU {@code goods_id} 为锚点）。
 */
@Service
public class GoodsCategoryItemSortService {

	public static final int MAX_CUSTOM_SORT_VALUE = 999_999;

	private final ItemsCategoryRepository itemsCategoryRepository;
	private final GoodsCategoryItemSortRepository sortRepository;
	private final ItemsRepository itemsRepository;
	private final ItemsRelCatsRepository itemsRelCatsRepository;
	private final ItemsListMultiLangApplier itemsListMultiLangApplier;
	private final ItemsCategoryMultiLangApplier itemsCategoryMultiLangApplier;

	public GoodsCategoryItemSortService(
			ItemsCategoryRepository itemsCategoryRepository,
			GoodsCategoryItemSortRepository sortRepository,
			ItemsRepository itemsRepository,
			ItemsRelCatsRepository itemsRelCatsRepository,
			ItemsListMultiLangApplier itemsListMultiLangApplier,
			ItemsCategoryMultiLangApplier itemsCategoryMultiLangApplier) {
		this.itemsCategoryRepository = itemsCategoryRepository;
		this.sortRepository = sortRepository;
		this.itemsRepository = itemsRepository;
		this.itemsRelCatsRepository = itemsRelCatsRepository;
		this.itemsListMultiLangApplier = itemsListMultiLangApplier;
		this.itemsCategoryMultiLangApplier = itemsCategoryMultiLangApplier;
	}

	/**
	 * 管理端获取指定三级销售分类的自定义商品排序列表（聚合 SPU 总库存、默认 SKU 售价/状态/主图与多语言标题）。
	 */
	public Map<String, Object> getCategoryItemSortList(
			long companyId, long jwtDistributorId, long categoryId, String countryCode) {
		ItemsCategory category = requireAuthorizedLevel3SalesCategory(companyId, jwtDistributorId, categoryId);
		String lang = StringUtils.hasText(countryCode) ? countryCode.trim() : "zh-CN";

		Map<String, Object> catRow = new LinkedHashMap<>();
		catRow.put("category_id", category.getCategoryId());
		catRow.put("category_name", category.getCategoryName() != null ? category.getCategoryName() : "");
		if (itemsCategoryMultiLangApplier != null) {
			itemsCategoryMultiLangApplier.apply(companyId, lang, List.of(catRow));
		}

		List<GoodsCategoryItemSort> sortRows = sortRepository.listByCompanyAndCategoryOrdered(companyId, categoryId);
		List<Map<String, Object>> list = new ArrayList<>();
		if (!sortRows.isEmpty()) {
			LinkedHashSet<Long> goodsIds = new LinkedHashSet<>();
			for (GoodsCategoryItemSort sr : sortRows) {
				if (sr.getGoodsId() != null && sr.getGoodsId() > 0L) {
					goodsIds.add(sr.getGoodsId());
				}
			}
			List<Items> skuRows = itemsRepository.listByCompanyAndGoodsIds(companyId, goodsIds);
			Map<Long, Items> anchorByGoodsId = new HashMap<>();
			Map<Long, Integer> storeSumByGoodsId = new HashMap<>();
			for (Items sku : skuRows) {
				if (sku == null || sku.getGoodsId() == null || sku.getGoodsId() <= 0L) {
					continue;
				}
				long gid = sku.getGoodsId();
				int s = sku.getStore() != null ? sku.getStore() : 0;
				storeSumByGoodsId.merge(gid, s, Integer::sum);
				Items existing = anchorByGoodsId.get(gid);
				if (existing == null || prefersAnchor(sku, existing)) {
					anchorByGoodsId.put(gid, sku);
				}
			}

			for (GoodsCategoryItemSort sr : sortRows) {
				Long gid = sr.getGoodsId();
				if (gid == null || !anchorByGoodsId.containsKey(gid)) {
					continue;
				}
				Items anchor = anchorByGoodsId.get(gid);
				Map<String, Object> fullRow = GoodsItemsListRowMapper.toRow(anchor);
				Map<String, Object> itemOut = new LinkedHashMap<>();
				itemOut.put("goods_id", gid);
				itemOut.put("item_id", anchor.getItemId());
				itemOut.put("default_item_id", anchor.getDefaultItemId() != null ? anchor.getDefaultItemId() : anchor.getItemId());
				itemOut.put("item_name", fullRow.get("item_name"));
				itemOut.put("item_bn", fullRow.get("item_bn"));
				itemOut.put("price", fullRow.get("price"));
				itemOut.put("approve_status", fullRow.get("approve_status"));
				itemOut.put("pics", fullRow.get("pics"));
				itemOut.put("store", storeSumByGoodsId.getOrDefault(gid, 0));
				itemOut.put("custom_sort", sr.getCustomSort());
				list.add(itemOut);
			}
			if (!list.isEmpty() && itemsListMultiLangApplier != null) {
				itemsListMultiLangApplier.applyToRows(companyId, lang, list);
				for (Map<String, Object> row : list) {
					row.remove("itemName");
					row.remove("brief");
					row.remove("intro");
				}
			}
		}

		Map<String, Object> result = new LinkedHashMap<>();
		result.put("category_id", category.getCategoryId());
		result.put("category_name", catRow.get("category_name"));
		result.put("category_level", category.getCategoryLevel());
		result.put("total_count", list.size());
		result.put("list", list);
		return result;
	}

	/**
	 * 管理端全量覆写指定三级销售分类的自定义商品排序。传空数组代表清空该分类全部自定义排序。
	 */
	@Transactional(rollbackFor = Exception.class)
	public void saveCategoryItemSort(
			long companyId, long jwtDistributorId, long categoryId, List<Map<String, Object>> rawItems) {
		requireAuthorizedLevel3SalesCategory(companyId, jwtDistributorId, categoryId);

		List<Map<String, Object>> input = rawItems != null ? rawItems : List.of();
		if (input.isEmpty()) {
			sortRepository.deleteByCompanyAndCategory(companyId, categoryId);
			return;
		}

		// 若调用方仅传 item_id 未传 goods_id，先批量反查 goods_id
		Set<Long> fallbackItemIds = new LinkedHashSet<>();
		for (Map<String, Object> entry : input) {
			if (entry == null) {
				continue;
			}
			long gid = parsePositiveLongOrZero(entry.get("goods_id"));
			if (gid <= 0L) {
				long iid = parsePositiveLongOrZero(entry.get("item_id"));
				if (iid > 0L) {
					fallbackItemIds.add(iid);
				}
			}
		}
		Map<Long, Long> itemToGoodsMap = new HashMap<>();
		if (!fallbackItemIds.isEmpty()) {
			for (Items it : itemsRepository.listByCompanyAndItemIds(companyId, fallbackItemIds)) {
				if (it != null && it.getItemId() != null) {
					long resolvedGid = it.getGoodsId() != null && it.getGoodsId() > 0L ? it.getGoodsId() : it.getItemId();
					itemToGoodsMap.put(it.getItemId(), resolvedGid);
				}
			}
		}

		LinkedHashMap<Long, Integer> parsedRanks = new LinkedHashMap<>();
		Set<Integer> seenSorts = new LinkedHashSet<>();
		for (Map<String, Object> entry : input) {
			if (entry == null) {
				throw new ResourceException("排序项不能为空");
			}
			long goodsId = parsePositiveLongOrZero(entry.get("goods_id"));
			if (goodsId <= 0L) {
				long itemId = parsePositiveLongOrZero(entry.get("item_id"));
				goodsId = itemToGoodsMap.getOrDefault(itemId, 0L);
			}
			if (goodsId <= 0L) {
				throw new ResourceException("商品ID无效");
			}
			int customSort = parseValidCustomSort(entry.get("custom_sort"));
			if (parsedRanks.containsKey(goodsId)) {
				throw new ResourceException("同一商品不能重复配置排序");
			}
			if (!seenSorts.add(customSort)) {
				throw new ResourceException("自定义排序值不能重复");
			}
			parsedRanks.put(goodsId, customSort);
		}

		// 校验商品归属本公司且确实关联当前三级销售分类
		List<Items> skuRows = itemsRepository.listByCompanyAndGoodsIds(companyId, parsedRanks.keySet());
		Map<Long, Set<Long>> candidateItemIdsByGoods = new HashMap<>();
		for (Items sku : skuRows) {
			if (sku == null || sku.getGoodsId() == null || sku.getGoodsId() <= 0L) {
				continue;
			}
			Set<Long> set = candidateItemIdsByGoods.computeIfAbsent(sku.getGoodsId(), k -> new LinkedHashSet<>());
			if (sku.getItemId() != null && sku.getItemId() > 0L) {
				set.add(sku.getItemId());
			}
			if (sku.getDefaultItemId() != null && sku.getDefaultItemId() > 0L) {
				set.add(sku.getDefaultItemId());
			}
		}
		for (Long requestedGoodsId : parsedRanks.keySet()) {
			if (!candidateItemIdsByGoods.containsKey(requestedGoodsId)) {
				throw new ResourceException("商品不存在: " + requestedGoodsId);
			}
		}

		Set<Long> allCandidateItemIds = new LinkedHashSet<>();
		candidateItemIdsByGoods.values().forEach(allCandidateItemIds::addAll);
		List<ItemsRelCats> relRows = itemsRelCatsRepository.listByCompanyIdAndItemIdIn(companyId, allCandidateItemIds);
		Set<Long> itemIdsInTargetCat = new LinkedHashSet<>();
		for (ItemsRelCats rel : relRows) {
			if (rel != null && Objects.equals(rel.getCategoryId(), categoryId) && rel.getItemId() != null) {
				itemIdsInTargetCat.add(rel.getItemId());
			}
		}
		for (Map.Entry<Long, Set<Long>> e : candidateItemIdsByGoods.entrySet()) {
			boolean matched = false;
			for (Long iid : e.getValue()) {
				if (itemIdsInTargetCat.contains(iid)) {
					matched = true;
					break;
				}
			}
			if (!matched) {
				throw new ResourceException("商品未关联当前分类，无法设置自定义排序");
			}
		}

		sortRepository.deleteByCompanyAndCategory(companyId, categoryId);
		int now = (int) (System.currentTimeMillis() / 1000L);
		for (Map.Entry<Long, Integer> e : parsedRanks.entrySet()) {
			GoodsCategoryItemSort entity = new GoodsCategoryItemSort();
			entity.setCompanyId(companyId);
			entity.setCategoryId(categoryId);
			entity.setGoodsId(e.getKey());
			entity.setCustomSort(e.getValue());
			entity.setCreated(now);
			entity.setUpdated(now);
			sortRepository.insert(entity);
		}
	}

	/**
	 * C 端默认商品列表解析激活态三级销售分类自定义排序（{@code goods_id -> custom_sort}，按 {@code custom_sort ASC} 有序）。
	 * 仅在无显式 {@code goodsSort}、无搜索 {@code keywords}、且单选三级销售分类时返回非空映射。
	 */
	public LinkedHashMap<Long, Integer> resolveActiveCustomGoodsRanks(
			long companyId, Object categoryIdRaw, Object goodsSortRaw, Object keywordsRaw) {
		if (goodsSortRaw != null && StringUtils.hasText(goodsSortRaw.toString())) {
			return new LinkedHashMap<>();
		}
		if (keywordsRaw != null && StringUtils.hasText(keywordsRaw.toString())) {
			return new LinkedHashMap<>();
		}
		long categoryId = parseSinglePositiveCategoryId(categoryIdRaw);
		if (categoryId <= 0L) {
			return new LinkedHashMap<>();
		}
		Optional<ItemsCategory> catOpt = itemsCategoryRepository.findEntityByCompanyAndCategoryId(companyId, categoryId);
		if (catOpt.isEmpty()) {
			return new LinkedHashMap<>();
		}
		ItemsCategory cat = catOpt.get();
		if (Boolean.TRUE.equals(cat.getIsMainCategory()) || !Integer.valueOf(3).equals(cat.getCategoryLevel())) {
			return new LinkedHashMap<>();
		}
		List<GoodsCategoryItemSort> rows = sortRepository.listByCompanyAndCategoryOrdered(companyId, categoryId);
		if (rows.isEmpty()) {
			return new LinkedHashMap<>();
		}
		LinkedHashMap<Long, Integer> out = new LinkedHashMap<>();
		for (GoodsCategoryItemSort row : rows) {
			if (row.getGoodsId() != null && row.getGoodsId() > 0L && row.getCustomSort() != null && row.getCustomSort() > 0) {
				out.putIfAbsent(row.getGoodsId(), row.getCustomSort());
			}
		}
		return out;
	}

	private ItemsCategory requireAuthorizedLevel3SalesCategory(long companyId, long jwtDistributorId, long categoryId) {
		if (categoryId <= 0L) {
			throw new ResourceException("分类不存在");
		}
		ItemsCategory cat = itemsCategoryRepository
				.findEntityByCompanyAndCategoryId(companyId, categoryId)
				.orElseThrow(() -> new ResourceException("分类不存在"));
		if (Boolean.TRUE.equals(cat.getIsMainCategory()) || !Integer.valueOf(3).equals(cat.getCategoryLevel())) {
			throw new ResourceException("仅三级销售分类支持设置自定义商品排序");
		}
		long catDist = cat.getDistributorId() != null ? cat.getDistributorId() : 0L;
		if (jwtDistributorId > 0L && catDist != jwtDistributorId) {
			throw new ResourceException("无权操作该店铺分类");
		}
		return cat;
	}

	private static boolean prefersAnchor(Items candidate, Items current) {
		boolean candDefault = Boolean.TRUE.equals(candidate.getIsDefault());
		boolean currDefault = Boolean.TRUE.equals(current.getIsDefault());
		if (candDefault != currDefault) {
			return candDefault;
		}
		long candId = candidate.getItemId() != null ? candidate.getItemId() : Long.MAX_VALUE;
		long currId = current.getItemId() != null ? current.getItemId() : Long.MAX_VALUE;
		return candId < currId;
	}

	private static long parsePositiveLongOrZero(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L ? n.longValue() : 0L;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0L ? v : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long parseSinglePositiveCategoryId(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L ? n.longValue() : 0L;
		}
		String s = raw.toString().trim();
		if (s.isEmpty() || s.contains(",")) {
			return 0L;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0L ? v : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parseValidCustomSort(Object raw) {
		if (raw == null || raw instanceof Boolean) {
			throw new ResourceException("自定义排序必须为不重复的正整数");
		}
		long val;
		if (raw instanceof Integer i) {
			val = i.longValue();
		} else if (raw instanceof Long l) {
			val = l.longValue();
		} else if (raw instanceof Number) {
			throw new ResourceException("自定义排序必须为不重复的正整数");
		} else {
			String s = raw.toString().trim();
			if (!s.matches("^[1-9]\\d*$")) {
				throw new ResourceException("自定义排序必须为不重复的正整数");
			}
			try {
				val = Long.parseLong(s);
			} catch (NumberFormatException e) {
				throw new ResourceException("自定义排序必须为不重复的正整数");
			}
		}
		if (val < 1L || val > MAX_CUSTOM_SORT_VALUE) {
			throw new ResourceException("自定义排序必须为1-" + MAX_CUSTOM_SORT_VALUE + "之间的正整数");
		}
		return (int) val;
	}
}
