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

package cn.shopex.ecshopx.promotions.service;

import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.promotions.domain.MarketingActivity;
import cn.shopex.ecshopx.promotions.domain.PromotionsItemsTag;
import cn.shopex.ecshopx.promotions.domain.SeckillActivity;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.PromotionsItemsTagMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillActivityMapper;
import cn.shopex.ecshopx.promotions.service.systemtag.MemberCrowdMatcher;
import cn.shopex.ecshopx.superadmin.service.ShopMenuService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class GoodsItemsListPromotionEnrichmentService {

	private static final List<String> SHOP_SCOPED_TAG_TYPES = List.of(
			"full_discount", "full_minus", "full_gift", "self_select", "plus_price_buy", "member_preference");
	private static final List<String> ACTIVITY_PRICE_TAG_TYPES = List.of("single_group", "normal", "limited_time_sale");

	private final PromotionsItemsTagMapper promotionsItemsTagMapper;
	private final MarketingActivityMapper marketingActivityMapper;
	private final SeckillActivityMapper seckillActivityMapper;
	private final MemberAccountService memberAccountService;
	private final ObjectMapper objectMapper;
	private final MemberCrowdMatcher memberCrowdMatcher;
	private final ShopMenuService shopMenuService;

	public GoodsItemsListPromotionEnrichmentService(PromotionsItemsTagMapper promotionsItemsTagMapper,
			MarketingActivityMapper marketingActivityMapper,
			SeckillActivityMapper seckillActivityMapper,
			MemberAccountService memberAccountService,
			ObjectMapper objectMapper,
			MemberCrowdMatcher memberCrowdMatcher,
			ShopMenuService shopMenuService) {
		this.promotionsItemsTagMapper = promotionsItemsTagMapper;
		this.marketingActivityMapper = marketingActivityMapper;
		this.seckillActivityMapper = seckillActivityMapper;
		this.memberAccountService = memberAccountService;
		this.objectMapper = objectMapper;
		this.memberCrowdMatcher = memberCrowdMatcher;
		this.shopMenuService = shopMenuService;
	}

	public void enrich(List<Map<String, Object>> rows) {
		doEnrich(rows, 0L, false);
	}

	public void enrich(List<Map<String, Object>> rows, long userId) {
		doEnrich(rows, userId, true);
	}

	private void doEnrich(List<Map<String, Object>> rows, long userId, boolean applyCrowd) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		Long companyId = null;
		for (Map<String, Object> row : rows) {
			Object c = row.get("company_id");
			if (c instanceof Number n && n.longValue() > 0) {
				companyId = n.longValue();
				break;
			}
		}
		if (companyId == null || companyId <= 0L) {
			return;
		}
		Set<Long> goodsIds = new LinkedHashSet<>();
		for (Map<String, Object> row : rows) {
			Object g = row.get("goods_id");
			if (g instanceof Number n && n.longValue() > 0) {
				goodsIds.add(n.longValue());
			}
		}
		if (goodsIds.isEmpty()) {
			return;
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		LambdaQueryWrapper<PromotionsItemsTag> w = new LambdaQueryWrapper<>();
		w.eq(PromotionsItemsTag::getCompanyId, companyId).le(PromotionsItemsTag::getStartTime, now).ge(PromotionsItemsTag::getEndTime, now)
				.and(q -> q.eq(PromotionsItemsTag::getIsAllItems, 1L).or().in(PromotionsItemsTag::getGoodsId, goodsIds));
		w.orderByDesc(PromotionsItemsTag::getActivityPrice);
		List<PromotionsItemsTag> tagRows = promotionsItemsTagMapper.selectList(w);

		Map<Long, Map<Long, Map<String, Object>>> byGoods = new LinkedHashMap<>();
		Map<Long, Map<String, Object>> allItems = new LinkedHashMap<>();
		for (PromotionsItemsTag t : tagRows) {
			Map<String, Object> data = tagToMap(t);
			Long pid = t.getPromotionId();
			if (pid == null) {
				continue;
			}
			if (t.getIsAllItems() != null && t.getIsAllItems() == 1L) {
				allItems.put(pid, data);
			} else if (t.getGoodsId() != null && t.getGoodsId() > 0L) {
				byGoods.computeIfAbsent(t.getGoodsId(), k -> new LinkedHashMap<>()).put(pid, data);
			}
		}

		Set<Long> marketingIds = new LinkedHashSet<>();
		marketingIds.addAll(allItems.keySet());
		for (Map<Long, Map<String, Object>> m : byGoods.values()) {
			marketingIds.addAll(m.keySet());
		}
		Map<Long, MarketingActivity> activityById = loadActivities(marketingIds);
		Map<Long, SeckillActivity> seckillById = loadSeckillActivities(marketingIds);

		for (Map<String, Object> items : rows) {
			Object g = items.get("goods_id");
			if (!(g instanceof Number gn) || gn.longValue() <= 0) {
				continue;
			}
			long goodsId = gn.longValue();
			Map<Long, Map<String, Object>> perGoods = byGoods.getOrDefault(goodsId, Map.of());
			List<Map<String, Object>> mergedActs = new ArrayList<>(perGoods.values());
			mergedActs.addAll(allItems.values());
			long itemDistributorId = longOrZero(items.get("distributor_id"));
			// 懒解析商品模式：standard（云店 menu_type=4）按 shop_ids 覆盖判断，platform 保持 source_id 互斥
			String productModel = null;
			List<Map<String, Object>> promotionActivity = new ArrayList<>();
			items.put("promotion_activity", promotionActivity);
			for (Map<String, Object> data : mergedActs) {
				Object pidObj = data.get("promotion_id");
				long promotionId = pidObj instanceof Number p ? p.longValue() : 0L;
				String tagType = data.get("tag_type") != null ? data.get("tag_type").toString() : "";
				if (SHOP_SCOPED_TAG_TYPES.contains(tagType)) {
					MarketingActivity ma = activityById.get(promotionId);
					if (productModel == null) {
						productModel = shopMenuService.resolveProductModelKeyForCompany(companyId);
					}
					if (!passesShopScope(ma, itemDistributorId, productModel)) {
						continue;
					}
					if ("member_preference".equals(tagType)
							&& !passesMemberPreferenceGrade(ma, userId, companyId)) {
						continue;
					}
					if (applyCrowd
							&& !memberCrowdMatcher.matchesFullCrowdActivity(
									companyId,
									userId,
									ma == null ? tagType : ma.getMarketingType(),
									ma == null ? null : ma.getMemberTagIds(),
									ma == null ? null : ma.getMemberTagMode())) {
						continue;
					}
				}
				if ("limited_time_sale".equals(tagType)) {
					SeckillActivity seckill = seckillById.get(promotionId);
					// PHP ItemsService::getPromotions — 平台/店铺限时特惠互斥，与详情 source_id 校验一致
					if (!passesLimitedTimeSaleShopScope(seckill, itemDistributorId)) {
						continue;
					}
					if (applyCrowd
							&& !memberCrowdMatcher.matchesLimitedTimeSale(
									companyId,
									userId,
									seckill.getSeckillType(),
									seckill.getMemberTagIds(),
									seckill.getMemberTagMode())) {
						continue;
					}
				}
				promotionActivity.add(data);
				if (ACTIVITY_PRICE_TAG_TYPES.contains(tagType)) {
					Object ap = data.get("activity_price");
					if (ap instanceof Number an) {
						// PHP ItemsService：只写 activity_price，保留原售价 price 供划线/列表展示
						items.put("activity_price", an.longValue());
					}
				}
			}
		}
	}

	/**
	 * Align PHP list tag filter for {@code limited_time_sale}: {@code source_id} must equal the
	 * (standard-replaced) item distributor context; optional distributor_id CSV must contain it.
	 */
	static boolean passesLimitedTimeSaleShopScope(SeckillActivity seckill, long itemDistributorId) {
		if (seckill == null) {
			return false;
		}
		long activitySourceId = seckill.getSourceId() != null ? seckill.getSourceId() : 0L;
		if (activitySourceId != itemDistributorId) {
			return false;
		}
		List<Long> activityDistributorIds = parseDistributorIdCsv(seckill.getDistributorId());
		if (!activityDistributorIds.isEmpty() && !activityDistributorIds.contains(itemDistributorId)) {
			return false;
		}
		return true;
	}

	private static List<Long> parseDistributorIdCsv(String raw) {
		if (!StringUtils.hasText(raw)) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (String p : raw.split(",")) {
			if (!StringUtils.hasText(p)) {
				continue;
			}
			try {
				long id = Long.parseLong(p.trim());
				if (id >= 0L) {
					out.add(id);
				}
			} catch (NumberFormatException ignored) {
				// skip
			}
		}
		return out;
	}

	private Map<Long, MarketingActivity> loadActivities(Set<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return Map.of();
		}
		List<MarketingActivity> list = marketingActivityMapper.selectBatchIds(ids);
		return list.stream().filter(Objects::nonNull).collect(Collectors.toMap(MarketingActivity::getMarketingId, a -> a, (a, b) -> a));
	}

	private Map<Long, SeckillActivity> loadSeckillActivities(Set<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return Map.of();
		}
		List<SeckillActivity> list = seckillActivityMapper.selectBatchIds(ids);
		if (list == null || list.isEmpty()) {
			return Map.of();
		}
		return list.stream()
				.filter(Objects::nonNull)
				.collect(Collectors.toMap(SeckillActivity::getSeckillId, a -> a, (a, b) -> a));
	}

	private boolean passesMemberPreferenceGrade(MarketingActivity ma, long userId, long companyId) {
		if (userId <= 0L || ma == null) {
			return true;
		}
		List<?> validGrade = decodeJsonList(ma.getValidGrade());
		if (validGrade.isEmpty()) {
			return true;
		}
		Long userGrade = resolveUserGrade(userId, companyId);
		if (userGrade != null && !gradeListContains(validGrade, userGrade)) {
			return false;
		}
		return true;
	}

	private List<?> decodeJsonList(String json) {
		if (!StringUtils.hasText(json)) {
			return List.of();
		}
		try {
			return objectMapper.readValue(json.trim(), new TypeReference<List<Object>>() {});
		} catch (Exception e) {
			return List.of();
		}
	}

	private static boolean gradeListContains(List<?> validGrade, long userGrade) {
		for (Object o : validGrade) {
			if (o instanceof Number n && n.longValue() == userGrade) {
				return true;
			}
			if (o != null) {
				String s = o.toString().trim();
				if (s.equals(String.valueOf(userGrade))) {
					return true;
				}
				try {
					if (Long.parseLong(s) == userGrade) {
						return true;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return false;
	}

	private Long resolveUserGrade(long userId, long companyId) {
		Map<String, Object> info = memberAccountService.getMemberInfo(userId, companyId);
		Object g = info.get("grade_id");
		if (g instanceof Number n) {
			return n.longValue();
		}
		if (g != null && StringUtils.hasText(g.toString())) {
			try {
				return Long.parseLong(g.toString().trim());
			} catch (NumberFormatException ignored) {
			}
		}
		return null;
	}

	/**
	 * platform 模式（menu_type=3）：店铺行必须命中活动 source_id（平台/店铺互斥，保持原逻辑）。
	 * 其余模式（standard 云店 menu_type=4 等）：对齐详情 {@code SkuValidMarketingActivityService}
	 * 的 shop_ids 覆盖判断 —— shop_ids 为空/all 时放行（平台全店活动），use_shop=1 时要求 shop_ids
	 * 覆盖当前门店；店铺自建活动 shop_ids 只含本店，天然只在本店列表展示，与创建侧互斥语义一致。
	 */
	private boolean passesShopScope(MarketingActivity ma, long itemDistributorId, String productModel) {
		if (ma == null) {
			return false;
		}
		if (!"platform".equals(productModel)) {
			List<String> shopIds = parseShopIdsAsStrings(ma.getShopIds());
			if (itemDistributorId > 0
					&& !shopIds.isEmpty()
					&& !shopIds.contains("all")
					&& !shopIds.contains(String.valueOf(itemDistributorId))) {
				return false;
			}
			return true;
		}
		if (!StringUtils.hasText(ma.getShopIds())) {
			return false;
		}
		List<Long> shopIds = parseShopIds(ma.getShopIds());
		List<Long> nonZero = shopIds.stream().filter(id -> id != null && id > 0).collect(Collectors.toList());
		if (itemDistributorId > 0) {
			if (!nonZero.isEmpty() && !nonZero.contains(itemDistributorId)) {
				return false;
			}
			long sourceId = ma.getSourceId() != null ? ma.getSourceId() : 0L;
			return itemDistributorId == sourceId;
		}
		if (!shopIds.isEmpty()) {
			Set<Long> set = new LinkedHashSet<>(shopIds);
			return set.contains(itemDistributorId);
		}
		return true;
	}

	/** 与详情侧 parseShopIds 语义一致：空/all → ["all"]，CSV 拆分并剔除空段与 0。 */
	private static List<String> parseShopIdsAsStrings(String raw) {
		if (!StringUtils.hasText(raw) || "all".equalsIgnoreCase(raw.trim())) {
			return List.of("all");
		}
		return Arrays.stream(raw.split(","))
				.map(String::trim)
				.filter(s -> StringUtils.hasText(s) && !"0".equals(s))
				.collect(Collectors.toList());
	}

	private List<Long> parseShopIds(String raw) {
		String t = raw.trim();
		if (t.startsWith("[") && t.endsWith("]")) {
			try {
				JsonNode arr = objectMapper.readTree(t);
				List<Long> out = new ArrayList<>();
				if (arr.isArray()) {
					for (JsonNode n : arr) {
						if (n.isNumber()) {
							out.add(n.longValue());
						} else if (n.isTextual()) {
							try {
								out.add(Long.parseLong(n.asText()));
							} catch (NumberFormatException ignored) {
								// skip
							}
						}
					}
				}
				return out;
			} catch (Exception e) {
				return List.of();
			}
		}
		if ("all".equalsIgnoreCase(t)) {
			return List.of();
		}
		String[] parts = t.split(",");
		List<Long> out = new ArrayList<>();
		for (String p : parts) {
			if (!StringUtils.hasText(p)) {
				continue;
			}
			try {
				out.add(Long.parseLong(p.trim()));
			} catch (NumberFormatException ignored) {
				// skip
			}
		}
		return out;
	}

	private Map<String, Object> tagToMap(PromotionsItemsTag t) {
		Map<String, Object> m = new LinkedHashMap<>();
		if (t.getPromotionId() != null) {
			m.put("promotion_id", t.getPromotionId());
		}
		m.put("tag_type", t.getTagType());
		if (t.getActivityPrice() != null) {
			m.put("activity_price", t.getActivityPrice());
		}
		if (t.getStartTime() != null) {
			m.put("start_time", t.getStartTime());
		}
		if (t.getEndTime() != null) {
			m.put("end_time", t.getEndTime());
		}
		if (t.getItemId() != null) {
			m.put("item_id", t.getItemId());
		}
		return m;
	}

	private static long longOrZero(Object v) {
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
