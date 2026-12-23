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

package cn.shopex.ecshopx.goods.service.pcdecoration;

import cn.shopex.ecshopx.goods.domain.ItemRelAttributes;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeValues;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.service.faq.GoodsFaqFrontService;
import cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * PC 装修挂件批量注水引擎（两阶段收集防 N+1 + 单数据源沙箱异常隔离 Fail-Safe）。
 */
@Component
public class GoodsPcDecorationEnricher {

	private static final Logger log = LoggerFactory.getLogger(GoodsPcDecorationEnricher.class);

	private final ItemsMapper itemsMapper;
	private final GoodsFaqFrontService faqFrontService;
	private final ItemRelAttributesRepository itemRelAttributesRepository;
	private final ItemsAttributesRepository itemsAttributesRepository;
	private final ItemsAttributeValuesRepository itemsAttributeValuesRepository;
	private final GoodsExtConfigService goodsExtConfigService;
	private final ObjectMapper objectMapper;

	@Autowired
	public GoodsPcDecorationEnricher(
			ItemsMapper itemsMapper,
			GoodsFaqFrontService faqFrontService,
			ItemRelAttributesRepository itemRelAttributesRepository,
			ItemsAttributesRepository itemsAttributesRepository,
			ItemsAttributeValuesRepository itemsAttributeValuesRepository,
			@Autowired(required = false) GoodsExtConfigService goodsExtConfigService,
			ObjectMapper objectMapper) {
		this.itemsMapper = itemsMapper;
		this.faqFrontService = faqFrontService;
		this.itemRelAttributesRepository = itemRelAttributesRepository;
		this.itemsAttributesRepository = itemsAttributesRepository;
		this.itemsAttributeValuesRepository = itemsAttributeValuesRepository;
		this.goodsExtConfigService = goodsExtConfigService;
		this.objectMapper = objectMapper;
	}

	/**
	 * 管理端装修回显只读预览字典（与原始 {@code widgets} 分离，防止前端回写动态快照）。
	 */
	public Map<String, Object> buildAdminResolvedMap(
			long companyId,
			long currentGoodsId,
			long currentDefaultItemId,
			List<Map<String, Object>> widgets) {
		Set<Long> compareGoodsIds = collectAllCompareGoodsIds(widgets, false);
		Map<Long, Map<String, Object>> goodsMap = batchLoadCompareGoodsSafe(companyId, compareGoodsIds);
		Map<String, Object> compareOut = new LinkedHashMap<>();
		for (Map.Entry<Long, Map<String, Object>> e : goodsMap.entrySet()) {
			compareOut.put(String.valueOf(e.getKey()), e.getValue());
		}

		List<Map<String, Object>> faqs = loadFaqsSafe(companyId, currentGoodsId, false).list();
		List<Map<String, Object>> itemParams = loadItemParamsSafe(companyId, currentDefaultItemId, false).list();

		Map<String, Object> resolved = new LinkedHashMap<>();
		resolved.put("compare_goods_map", compareOut);
		resolved.put("faqs", faqs);
		resolved.put("item_params", itemParams);
		return resolved;
	}

	/**
	 * C 端 View-Ready 挂件列表：自动过滤不可见、空数据或发生数据源故障降级的动态挂件。
	 */
	public List<Map<String, Object>> buildFrontWidgets(
			long companyId,
			long currentGoodsId,
			long currentDefaultItemId,
			List<Map<String, Object>> widgets) {
		if (widgets == null || widgets.isEmpty()) {
			return List.of();
		}

		// Phase 1: 跨挂件一次性收集所需数据源，消除循环 N+1
		Set<Long> compareGoodsIds = collectAllCompareGoodsIds(widgets, true);
		boolean needFaq = hasVisibleType(widgets, GoodsPcDecorationValidator.TYPE_FAQ);
		boolean needParams = hasVisibleType(widgets, GoodsPcDecorationValidator.TYPE_ITEM_PARAMS);

		// Phase 2: 批量加载各异构数据源（每个数据源独立 Fail-Safe 隔离）
		Map<Long, Map<String, Object>> compareGoodsMap =
				compareGoodsIds.isEmpty() ? Map.of() : batchLoadCompareGoodsSafe(companyId, compareGoodsIds);
		LoadResult faqsResult =
				needFaq ? loadFaqsSafe(companyId, currentGoodsId, true) : LoadResult.emptyOk();
		LoadResult paramsResult =
				needParams ? loadItemParamsSafe(companyId, currentDefaultItemId, true) : LoadResult.emptyOk();

		// Phase 3: 按顺序组装 C 端 View-Ready 列表
		List<Map<String, Object>> out = new ArrayList<>(widgets.size());
		for (Map<String, Object> w : widgets) {
			if (!isVisible(w)) {
				continue;
			}
			String type = str(w.get("type"));
			Map<String, Object> data = asMap(w.get("data"));
			Map<String, Object> config = asMap(w.get("config"));

			switch (type) {
				case GoodsPcDecorationValidator.TYPE_EXTERNAL_PAGE -> {
					String url = str(data.get("url"));
					if (StringUtils.hasText(url)) {
						out.add(buildWidgetEnvelope(w, false, Map.of("url", url)));
					}
				}
				case GoodsPcDecorationValidator.TYPE_RICH_TEXT -> {
					String content = str(data.get("content"));
					if (StringUtils.hasText(content)) {
						out.add(buildWidgetEnvelope(w, false, Map.of("content", content)));
					}
				}
				case GoodsPcDecorationValidator.TYPE_HOTZONE_IMAGE -> {
					String imgUrl = str(data.get("img_url"));
					if (StringUtils.hasText(imgUrl)) {
						Map<String, Object> payload = new LinkedHashMap<>();
						payload.put("img_url", imgUrl);
						payload.put("zones", data.getOrDefault("zones", List.of()));
						out.add(buildWidgetEnvelope(w, false, payload));
					}
				}
				case GoodsPcDecorationValidator.TYPE_GOODS_COMPARE -> {
					Map<String, Object> cmpPayload =
							assembleComparePayload(currentGoodsId, data, compareGoodsMap);
					if (cmpPayload != null) {
						out.add(buildWidgetEnvelope(w, false, cmpPayload));
					}
				}
				case GoodsPcDecorationValidator.TYPE_FAQ -> {
					if (!faqsResult.degraded() && !faqsResult.list().isEmpty()) {
						int limit = parsePositiveInt(config.get("limit"), 0);
						List<Map<String, Object>> allFaqs = faqsResult.list();
						List<Map<String, Object>> sliced =
								(limit > 0 && allFaqs.size() > limit)
										? allFaqs.subList(0, limit)
										: allFaqs;
						Map<String, Object> payload = new LinkedHashMap<>();
						payload.put("total", allFaqs.size());
						payload.put("has_more", allFaqs.size() > sliced.size());
						payload.put("list", sliced);
						out.add(buildWidgetEnvelope(w, false, payload));
					}
				}
				case GoodsPcDecorationValidator.TYPE_ITEM_PARAMS -> {
					if (!paramsResult.degraded() && !paramsResult.list().isEmpty()) {
						Map<String, Object> payload = new LinkedHashMap<>();
						payload.put("list", paramsResult.list());
						out.add(buildWidgetEnvelope(w, false, payload));
					}
				}
				case GoodsPcDecorationValidator.TYPE_TRADE_RATE -> {
					// 评价跨订单模块且含分页交互，C 端下发 lazy:true 交由前端按需拉取现有评价接口
					out.add(buildWidgetEnvelope(w, true, null));
				}
				default -> {
					// 未知扩展类型静默跳过
				}
			}
		}
		return out;
	}

	private static Map<String, Object> assembleComparePayload(
			long currentGoodsId,
			Map<String, Object> data,
			Map<Long, Map<String, Object>> compareGoodsMap) {
		Object rawIds = data.get("goods_ids");
		if (!(rawIds instanceof Collection<?> idCol) || idCol.isEmpty()) {
			return null;
		}
		List<Long> validGoodsIds = new ArrayList<>();
		List<Map<String, Object>> products = new ArrayList<>();
		for (Object idObj : idCol) {
			long gid = parseLong(idObj);
			Map<String, Object> gInfo = compareGoodsMap.get(gid);
			if (gInfo == null) {
				continue;
			}
			validGoodsIds.add(gid);
			Map<String, Object> pCopy = new LinkedHashMap<>(gInfo);
			pCopy.put("is_current", gid == currentGoodsId);
			products.add(pCopy);
		}
		if (products.isEmpty()) {
			return null;
		}

		List<Map<String, Object>> alignedRows = new ArrayList<>();
		Object rawRows = data.get("rows");
		if (rawRows instanceof Collection<?> rowCol) {
			for (Object rObj : rowCol) {
				if (!(rObj instanceof Map<?, ?> rm)) {
					continue;
				}
				String label = str(rm.get("label"));
				Map<String, Object> valMap = asMap(rm.get("values"));
				List<String> alignedValues = new ArrayList<>(validGoodsIds.size());
				for (long gid : validGoodsIds) {
					Object cell = valMap.get(String.valueOf(gid));
					String cellText = cell != null ? cell.toString().trim() : "";
					alignedValues.add(cellText.isEmpty() ? "-" : cellText);
				}
				Map<String, Object> rowOut = new LinkedHashMap<>();
				rowOut.put("label", label);
				rowOut.put("values", alignedValues);
				alignedRows.add(rowOut);
			}
		}

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("products", products);
		payload.put("rows", alignedRows);
		return payload;
	}

	private Map<Long, Map<String, Object>> batchLoadCompareGoodsSafe(
			long companyId, Set<Long> goodsIds) {
		if (companyId <= 0L || goodsIds == null || goodsIds.isEmpty()) {
			return Map.of();
		}
		try {
			// 最小列投影：绝不读取 intro 大字段
			LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
			w.select(
							Items::getItemId,
							Items::getGoodsId,
							Items::getDefaultItemId,
							Items::getIsDefault,
							Items::getItemName,
							Items::getPics,
							Items::getPrice,
							Items::getMarketPrice,
							Items::getApproveStatus)
					.eq(Items::getCompanyId, companyId)
					.eq(Items::getDistributorId, 0)
					.in(Items::getGoodsId, goodsIds);
			List<Items> rows = itemsMapper.selectList(w);
			if (rows == null || rows.isEmpty()) {
				return Map.of();
			}

			Map<Long, Items> chosenByGoodsId = new LinkedHashMap<>();
			for (Items r : rows) {
				if (r == null || r.getGoodsId() == null || r.getGoodsId() <= 0L) {
					continue;
				}
				long gid = r.getGoodsId();
				Items prev = chosenByGoodsId.get(gid);
				if (prev == null || skuPriority(r) > skuPriority(prev)) {
					chosenByGoodsId.put(gid, r);
				}
			}

			Map<Long, String> urlKeys =
					goodsExtConfigService != null
							? goodsExtConfigService.mapUrlKeyByGoodsIds(companyId, chosenByGoodsId.keySet())
							: Map.of();

			Map<Long, Map<String, Object>> out = new LinkedHashMap<>();
			for (Map.Entry<Long, Items> e : chosenByGoodsId.entrySet()) {
				long gid = e.getKey();
				Items sku = e.getValue();
				Map<String, Object> info = new LinkedHashMap<>();
				info.put("goods_id", gid);
				info.put("item_id", sku.getItemId());
				info.put("item_name", sku.getItemName() != null ? sku.getItemName() : "");
				info.put("pic", extractFirstPic(sku.getPics()));
				info.put("price", sku.getPrice() != null ? sku.getPrice() : 0);
				info.put("market_price", sku.getMarketPrice() != null ? sku.getMarketPrice() : 0);
				info.put("approve_status", sku.getApproveStatus() != null ? sku.getApproveStatus() : "");
				String urlKey = urlKeys.get(gid);
				if (StringUtils.hasText(urlKey)) {
					info.put("url_key", urlKey);
				}
				out.put(gid, info);
			}
			return out;
		} catch (Exception ex) {
			log.warn("PC decoration compare goods enrich degraded: companyId={} goodsIds={}", companyId, goodsIds, ex);
			return Map.of();
		}
	}

	@SuppressWarnings("unchecked")
	private LoadResult loadFaqsSafe(long companyId, long goodsId, boolean frontOnly) {
		if (companyId <= 0L || goodsId <= 0L || faqFrontService == null) {
			return LoadResult.emptyOk();
		}
		try {
			Map<String, Object> faqRes = faqFrontService.listForFront(companyId, goodsId, null, List.of());
			Object listObj = faqRes != null ? faqRes.get("list") : null;
			if (listObj instanceof List<?> list) {
				return new LoadResult((List<Map<String, Object>>) list, false);
			}
			return LoadResult.emptyOk();
		} catch (Exception ex) {
			log.warn("PC decoration FAQ enrich degraded (front={}): companyId={} goodsId={}", frontOnly, companyId, goodsId, ex);
			return LoadResult.degradedResult();
		}
	}

	private LoadResult loadItemParamsSafe(long companyId, long defaultItemId, boolean frontOnly) {
		if (companyId <= 0L || defaultItemId <= 0L || itemRelAttributesRepository == null) {
			return LoadResult.emptyOk();
		}
		try {
			List<ItemRelAttributes> relRows =
					itemRelAttributesRepository.listByCompanyItemIdsAndAttributeType(
							companyId, List.of(defaultItemId), "item_params");
			if (relRows == null || relRows.isEmpty()) {
				return LoadResult.emptyOk();
			}
			Set<Long> attrIds = new LinkedHashSet<>();
			Set<Long> valIds = new LinkedHashSet<>();
			for (ItemRelAttributes r : relRows) {
				if (r.getAttributeId() != null && r.getAttributeId() > 0L) {
					attrIds.add(r.getAttributeId());
				}
				if (r.getAttributeValueId() != null && r.getAttributeValueId() > 0L) {
					valIds.add(r.getAttributeValueId());
				}
			}
			Map<Long, String> attrNames = new HashMap<>();
			if (!attrIds.isEmpty()) {
				for (ItemsAttributes a : itemsAttributesRepository.listByCompanyAndAttributeIdsIn(companyId, attrIds)) {
					if (a != null && a.getAttributeId() != null) {
						attrNames.put(a.getAttributeId(), a.getAttributeName() != null ? a.getAttributeName() : "");
					}
				}
			}
			Map<Long, String> valNames = new HashMap<>();
			if (!valIds.isEmpty() && itemsAttributeValuesRepository != null) {
				for (ItemsAttributeValues v : itemsAttributeValuesRepository.listByCompanyAndAttributeValueIdsIn(companyId, valIds)) {
					if (v != null && v.getAttributeValueId() != null) {
						valNames.put(v.getAttributeValueId(), v.getAttributeValue() != null ? v.getAttributeValue() : "");
					}
				}
			}

			List<Map<String, Object>> out = new ArrayList<>(relRows.size());
			for (ItemRelAttributes r : relRows) {
				long aid = r.getAttributeId() != null ? r.getAttributeId() : 0L;
				long avId = r.getAttributeValueId() != null ? r.getAttributeValueId() : 0L;
				String customVal = r.getCustomAttributeValue();
				String displayVal =
						StringUtils.hasText(customVal)
								? customVal.trim()
								: valNames.getOrDefault(avId, "");
				String attrName = attrNames.getOrDefault(aid, "");
				if (!StringUtils.hasText(attrName) && !StringUtils.hasText(displayVal)) {
					continue;
				}
				Map<String, Object> pm = new LinkedHashMap<>();
				pm.put("attribute_id", aid);
				pm.put("attribute_name", attrName);
				pm.put("attribute_value_id", avId);
				pm.put("attribute_value_name", displayVal);
				out.add(pm);
			}
			return new LoadResult(out, false);
		} catch (Exception ex) {
			log.warn("PC decoration item_params enrich degraded (front={}): companyId={} itemId={}", frontOnly, companyId, defaultItemId, ex);
			return LoadResult.degradedResult();
		}
	}

	private String extractFirstPic(String picsRaw) {
		if (!StringUtils.hasText(picsRaw)) {
			return "";
		}
		String trimmed = picsRaw.trim();
		if (trimmed.startsWith("[")) {
			try {
				JsonNode arr = objectMapper.readTree(trimmed);
				if (arr.isArray() && !arr.isEmpty()) {
					return arr.get(0).asText("");
				}
			} catch (Exception ignored) {
				return "";
			}
		}
		return trimmed;
	}

	private static int skuPriority(Items r) {
		int score = 0;
		if ("onsale".equalsIgnoreCase(r.getApproveStatus())) {
			score += 2;
		}
		if (Boolean.TRUE.equals(r.getIsDefault())) {
			score += 1;
		}
		return score;
	}

	private static Set<Long> collectAllCompareGoodsIds(
			List<Map<String, Object>> widgets, boolean visibleOnly) {
		Set<Long> ids = new LinkedHashSet<>();
		if (widgets == null) {
			return ids;
		}
		for (Map<String, Object> w : widgets) {
			if (visibleOnly && !isVisible(w)) {
				continue;
			}
			if (!GoodsPcDecorationValidator.TYPE_GOODS_COMPARE.equals(str(w.get("type")))) {
				continue;
			}
			Map<String, Object> data = asMap(w.get("data"));
			Object gids = data.get("goods_ids");
			if (gids instanceof Collection<?> c) {
				for (Object o : c) {
					long id = parseLong(o);
					if (id > 0L) {
						ids.add(id);
					}
				}
			}
		}
		return ids;
	}

	private static boolean hasVisibleType(List<Map<String, Object>> widgets, String targetType) {
		for (Map<String, Object> w : widgets) {
			if (isVisible(w) && targetType.equals(str(w.get("type")))) {
				return true;
			}
		}
		return false;
	}

	private static Map<String, Object> buildWidgetEnvelope(
			Map<String, Object> rawWidget, boolean lazy, Object payload) {
		Map<String, Object> env = new LinkedHashMap<>();
		env.put("id", str(rawWidget.get("id")));
		env.put("type", str(rawWidget.get("type")));
		env.put("title", str(rawWidget.get("title")));
		env.put("lazy", lazy);
		env.put("config", asMap(rawWidget.get("config")));
		env.put("payload", payload);
		return env;
	}

	private static boolean isVisible(Map<String, Object> w) {
		if (w == null) {
			return false;
		}
		Object v = w.get("visible");
		if (v == null) {
			return true;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		String s = v.toString().trim();
		return !"false".equalsIgnoreCase(s) && !"0".equals(s);
	}

	private static Map<String, Object> asMap(Object o) {
		Map<String, Object> out = new LinkedHashMap<>();
		if (o instanceof Map<?, ?> m) {
			for (Map.Entry<?, ?> e : m.entrySet()) {
				if (e.getKey() != null) {
					out.put(e.getKey().toString(), e.getValue());
				}
			}
		}
		return out;
	}

	private static long parseLong(Object o) {
		if (o instanceof Number n) {
			return n.longValue();
		}
		if (o != null) {
			try {
				return Long.parseLong(o.toString().trim());
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}

	private static int parsePositiveInt(Object o, int defaultVal) {
		long v = parseLong(o);
		return v > 0 && v <= Integer.MAX_VALUE ? (int) v : defaultVal;
	}

	private static String str(Object o) {
		return o == null ? "" : o.toString().trim();
	}

	private record LoadResult(List<Map<String, Object>> list, boolean degraded) {
		static LoadResult emptyOk() {
			return new LoadResult(List.of(), false);
		}

		static LoadResult degradedResult() {
			return new LoadResult(List.of(), true);
		}
	}
}
