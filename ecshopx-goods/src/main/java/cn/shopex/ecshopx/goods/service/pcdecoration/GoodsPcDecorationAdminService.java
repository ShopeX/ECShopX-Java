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

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import cn.shopex.ecshopx.goods.domain.ItemRelAttributes;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper;
import cn.shopex.ecshopx.goods.service.items.ItemsRelAttrValuesQueryService;
import cn.shopex.ecshopx.goods.service.items.ItemsRelAttrValuesQueryService.ItemDetailAttrData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 管理端商品 PC 端装修服务：
 * 入参仅接收 {@code config}（与商品 {@code intro} 组件式详情及模板装修保持一致，由前端控制 JSON 内容，后端原样透传存取）。
 */
@Service
public class GoodsPcDecorationAdminService {

	public static final int MAX_CONFIG_BYTES = 2 * 1024 * 1024;
	public static final int MAX_COMPARE_GOODS = 5;
	public static final int MAX_COMPARE_ATTRIBUTES = 50;
	private static final String UNSUPPORTED = "不支持";

	private final GoodsPcDecorationRepository decorationRepository;
	private final ItemsRepository itemsRepository;
	private final GoodsPcDecorationCacheService cacheService;
	private final IntroHtmlDataImageUploadService introImageUploadService;
	private final ObjectMapper objectMapper;
	private final ItemRelAttributesRepository itemRelAttributesRepository;
	private final ItemsRelAttrValuesQueryService itemsRelAttrValuesQueryService;
	private final ItemsAttributesRepository itemsAttributesRepository;
	private final ItemsAttributeCategoriesRepository itemsAttributeCategoriesRepository;

	public GoodsPcDecorationAdminService(
			GoodsPcDecorationRepository decorationRepository,
			ItemsRepository itemsRepository,
			GoodsPcDecorationCacheService cacheService,
			IntroHtmlDataImageUploadService introImageUploadService,
			ObjectMapper objectMapper) {
		this(
				decorationRepository,
				itemsRepository,
				cacheService,
				introImageUploadService,
				objectMapper,
				null,
				null,
				null,
				null);
	}

	public GoodsPcDecorationAdminService(
			GoodsPcDecorationRepository decorationRepository,
			ItemsRepository itemsRepository,
			GoodsPcDecorationCacheService cacheService,
			IntroHtmlDataImageUploadService introImageUploadService,
			ObjectMapper objectMapper,
			ItemRelAttributesRepository itemRelAttributesRepository,
			ItemsRelAttrValuesQueryService itemsRelAttrValuesQueryService) {
		this(
				decorationRepository,
				itemsRepository,
				cacheService,
				introImageUploadService,
				objectMapper,
				itemRelAttributesRepository,
				itemsRelAttrValuesQueryService,
				null,
				null);
	}

	@Autowired
	public GoodsPcDecorationAdminService(
			GoodsPcDecorationRepository decorationRepository,
			ItemsRepository itemsRepository,
			GoodsPcDecorationCacheService cacheService,
			@Autowired(required = false) IntroHtmlDataImageUploadService introImageUploadService,
			ObjectMapper objectMapper,
			@Autowired(required = false) ItemRelAttributesRepository itemRelAttributesRepository,
			@Autowired(required = false) ItemsRelAttrValuesQueryService itemsRelAttrValuesQueryService,
			@Autowired(required = false) ItemsAttributesRepository itemsAttributesRepository,
			@Autowired(required = false) ItemsAttributeCategoriesRepository itemsAttributeCategoriesRepository) {
		this.decorationRepository = decorationRepository;
		this.itemsRepository = itemsRepository;
		this.cacheService = cacheService;
		this.introImageUploadService = introImageUploadService;
		this.objectMapper = objectMapper;
		this.itemRelAttributesRepository = itemRelAttributesRepository;
		this.itemsRelAttrValuesQueryService = itemsRelAttrValuesQueryService;
		this.itemsAttributesRepository = itemsAttributesRepository;
		this.itemsAttributeCategoriesRepository = itemsAttributeCategoriesRepository;
	}

	/**
	 * 分页查询当前商品已配置的参数（参数名称、参数分类、参数值），供商品 PC 端装修选择。
	 */
	public Map<String, Object> getItemParamsPage(
			long companyId,
			long goodsOrItemId,
			Long attributeCategoryId,
			String attributeName,
			int page,
			int pageSize,
			String countryCode) {
		if (goodsOrItemId <= 0L) {
			throw new BadRequestException("goods_id 参数无效");
		}
		if (page < 1) {
			throw new BadRequestException("分页参数错误");
		}
		if (pageSize < 1 || pageSize > 1000) {
			throw new BadRequestException("每页最多查询1000条数据");
		}
		long defaultItemId = resolveDefaultItemIdOrThrow(companyId, goodsOrItemId);
		if (itemRelAttributesRepository == null || itemsRelAttrValuesQueryService == null) {
			return Map.of("total_count", 0L, "list", List.of());
		}

		List<ItemRelAttributes> relRows =
				itemRelAttributesRepository.listByCompanyItemIdsAndAttributeType(
						companyId, List.of(defaultItemId), "item_params");
		ItemDetailAttrData ad = itemsRelAttrValuesQueryService.assemble(companyId, relRows, countryCode);

		String keyword = StringUtils.hasText(attributeName) ? attributeName.trim().toLowerCase(Locale.ROOT) : null;
		List<Map<String, Object>> filtered = new ArrayList<>();
		for (Map<String, Object> row : ad.itemParams) {
			if (attributeCategoryId != null) {
				Object catObj = row.get("attribute_category_id");
				long rowCatId = catObj instanceof Number n ? n.longValue() : -1L;
				if (rowCatId != attributeCategoryId.longValue()) {
					continue;
				}
			}
			if (keyword != null) {
				String rowName =
						row.get("attribute_name") != null
								? row.get("attribute_name").toString().toLowerCase(Locale.ROOT)
								: "";
				if (!rowName.contains(keyword)) {
					continue;
				}
			}
			filtered.add(row);
		}

		long totalCount = filtered.size();
		long fromIndexLong = (long) (page - 1) * pageSize;
		List<Map<String, Object>> pageList =
				fromIndexLong >= totalCount
						? List.of()
						: new ArrayList<>(
								filtered.subList(
										(int) fromIndexLong, (int) Math.min(totalCount, fromIndexLong + pageSize)));

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", totalCount);
		out.put("list", pageList);
		return out;
	}

	/**
	 * 批量查询对比商品在指定参数上的值，供商品 PC 装修产品对比编辑器写入 config。
	 * 只返回对比商品列；当前商品由前端自行渲染。
	 */
	public Map<String, Object> compareItemParams(long companyId, JsonNode body) {
		if (body == null || body.isNull() || !body.isObject()) {
			throw new BadRequestException("请求参数不能为空");
		}
		List<Long> goodsIds = parsePositiveIdList(body.get("goods_ids"), "goods_ids");
		List<Long> attributeIds = parsePositiveIdList(body.get("attribute_ids"), "attribute_ids");
		if (goodsIds.size() > MAX_COMPARE_GOODS) {
			throw new BadRequestException("对比商品最多" + MAX_COMPARE_GOODS + "个");
		}
		if (attributeIds.size() > MAX_COMPARE_ATTRIBUTES) {
			throw new BadRequestException("对比参数最多" + MAX_COMPARE_ATTRIBUTES + "个");
		}
		String countryCode = "zh-CN";
		JsonNode countryNode = body.get("country_code");
		if (countryNode != null && countryNode.isTextual() && StringUtils.hasText(countryNode.asText())) {
			countryCode = countryNode.asText().trim();
		}

		List<Map<String, Object>> products = new ArrayList<>();
		List<Long> defaultItemIds = new ArrayList<>();
		for (Long goodsOrItemId : goodsIds) {
			Items sku = resolveDefaultSkuOrNull(companyId, goodsOrItemId);
			if (sku == null) {
				products.add(missingProduct(goodsOrItemId));
				defaultItemIds.add(null);
			} else {
				long defaultItemId =
						sku.getDefaultItemId() != null && sku.getDefaultItemId() > 0L
								? sku.getDefaultItemId()
								: sku.getItemId();
				defaultItemIds.add(defaultItemId);
				products.add(toCompareProduct(sku, goodsOrItemId));
			}
		}

		Map<Long, Map<Long, List<String>>> valuesByItemAndAttr = new HashMap<>();
		Map<Long, Map<String, Object>> assembledMeta = new HashMap<>();
		if (itemRelAttributesRepository != null
				&& itemsRelAttrValuesQueryService != null
				&& !defaultItemIds.stream().filter(id -> id != null && id > 0L).toList().isEmpty()) {
			List<Long> itemIds =
					defaultItemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
			List<ItemRelAttributes> relRows =
					itemRelAttributesRepository.listByCompanyItemIdsAndAttributeType(
							companyId, itemIds, "item_params");
			Map<Long, List<ItemRelAttributes>> relByItem = new LinkedHashMap<>();
			if (relRows != null) {
				for (ItemRelAttributes row : relRows) {
					if (row.getItemId() == null) {
						continue;
					}
					relByItem.computeIfAbsent(row.getItemId(), k -> new ArrayList<>()).add(row);
				}
			}
			for (Long itemId : itemIds) {
				List<ItemRelAttributes> itemRels = relByItem.getOrDefault(itemId, List.of());
				ItemDetailAttrData ad =
						itemsRelAttrValuesQueryService.assemble(companyId, itemRels, countryCode);
				Map<Long, List<String>> attrValues = new LinkedHashMap<>();
				for (Map<String, Object> param : ad.itemParams) {
					Object aidObj = param.get("attribute_id");
					if (!(aidObj instanceof Number n) || n.longValue() <= 0L) {
						continue;
					}
					long aid = n.longValue();
					assembledMeta.putIfAbsent(aid, param);
					String val =
							param.get("attribute_value_name") != null
									? param.get("attribute_value_name").toString().trim()
									: "";
					if (!StringUtils.hasText(val)) {
						continue;
					}
					attrValues.computeIfAbsent(aid, k -> new ArrayList<>()).add(val);
				}
				valuesByItemAndAttr.put(itemId, attrValues);
			}
		}

		Map<Long, ItemsAttributes> attrById = loadAttributeDefs(companyId, attributeIds);
		Map<Long, String> categoryNames = loadCategoryNames(companyId, attrById.values(), assembledMeta);

		List<Map<String, Object>> rows = new ArrayList<>();
		for (Long attributeId : attributeIds) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("attribute_id", attributeId);
			Map<String, Object> meta = assembledMeta.get(attributeId);
			ItemsAttributes attrDef = attrById.get(attributeId);
			String attrName = "";
			Long catId = null;
			if (meta != null) {
				if (meta.get("attribute_name") != null) {
					attrName = meta.get("attribute_name").toString();
				}
				Object catObj = meta.get("attribute_category_id");
				if (catObj instanceof Number n && n.longValue() > 0L) {
					catId = n.longValue();
				}
			}
			if (!StringUtils.hasText(attrName) && attrDef != null && attrDef.getAttributeName() != null) {
				attrName = attrDef.getAttributeName();
			}
			if (catId == null
					&& attrDef != null
					&& attrDef.getAttributeCategoryId() != null
					&& attrDef.getAttributeCategoryId() > 0L) {
				catId = attrDef.getAttributeCategoryId();
			}
			String catName = null;
			if (meta != null && meta.get("attribute_category_name") != null) {
				catName = meta.get("attribute_category_name").toString();
			} else if (catId != null) {
				catName = categoryNames.get(catId);
			}
			row.put("attribute_name", attrName);
			row.put("attribute_category_id", catId);
			row.put("attribute_category_name", catName);

			List<String> values = new ArrayList<>();
			for (int i = 0; i < goodsIds.size(); i++) {
				Long itemId = defaultItemIds.get(i);
				if (itemId == null) {
					values.add(UNSUPPORTED);
					continue;
				}
				List<String> cell =
						valuesByItemAndAttr
								.getOrDefault(itemId, Map.of())
								.getOrDefault(attributeId, List.of());
				values.add(cell.isEmpty() ? UNSUPPORTED : String.join(" / ", cell));
			}
			row.put("values", values);
			rows.add(row);
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("products", products);
		out.put("rows", rows);
		return out;
	}

	public Map<String, Object> getDecoration(long companyId, long goodsId, long distributorId) {
		if (goodsId <= 0L) {
			throw new BadRequestException("goods_id 参数无效");
		}
		requireGoodsExists(companyId, goodsId);
		long distId = Math.max(0L, distributorId);

		GoodsPcDecoration row = decorationRepository.findByKey(companyId, goodsId, distId);
		String config = row != null && row.getWidgetsJson() != null ? row.getWidgetsJson() : "";
		int widgetCount =
				row != null && row.getWidgetCount() != null
						? Math.max(0, row.getWidgetCount())
						: countElements(config);
		int isEnabled = row != null && row.getIsEnabled() != null ? row.getIsEnabled() : 1;
		int version = row != null && row.getVersion() != null ? row.getVersion() : 0;
		Integer updated = row != null ? row.getUpdated() : null;

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", goodsId);
		out.put("distributor_id", distId);
		out.put("configured", widgetCount > 0 && StringUtils.hasText(config));
		out.put("is_enabled", isEnabled);
		out.put("widget_count", widgetCount);
		out.put("version", version);
		out.put("updated", updated);
		out.put("config", config);
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> saveDecoration(
			long companyId, long goodsId, long distributorId, Object rawBody) {
		if (goodsId <= 0L) {
			throw new BadRequestException("goods_id 参数无效");
		}
		requireGoodsExists(companyId, goodsId);
		if (rawBody == null || (rawBody instanceof JsonNode jn && jn.isNull())) {
			throw new BadRequestException("请求参数不能为空");
		}

		long distId = Math.max(0L, distributorId);
		Object rawConfig = extractRequiredConfigField(rawBody);
		String config = normalizeRawConfig(companyId, rawConfig);
		int widgetCount = countElements(config);

		GoodsPcDecoration saved =
				decorationRepository.saveWithOptimisticLock(
						companyId,
						goodsId,
						distId,
						1,
						config,
						widgetCount,
						null);
		cacheService.evictAfterCommit(companyId, goodsId, distId);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", goodsId);
		out.put("distributor_id", distId);
		out.put("configured", widgetCount > 0 && StringUtils.hasText(config));
		out.put("is_enabled", saved.getIsEnabled());
		out.put("widget_count", widgetCount);
		out.put("version", saved.getVersion());
		out.put("updated", saved.getUpdated());
		out.put("config", config);
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteByCompanyAndGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return;
		}
		List<Long> distIds =
				new ArrayList<>(decorationRepository.listDistributorIdsByGoodsId(companyId, goodsId));
		if (!distIds.contains(0L)) {
			distIds.add(0L);
		}
		decorationRepository.deleteByCompanyAndGoodsId(companyId, goodsId);
		cacheService.evictBatchAfterCommit(companyId, goodsId, distIds);
	}

	private static Object extractRequiredConfigField(Object rawBody) {
		if (rawBody instanceof JsonNode objNode) {
			if (!objNode.isObject() || !objNode.has("config")) {
				throw new BadRequestException("缺少 config 参数");
			}
			return objNode.get("config");
		}
		if (rawBody instanceof Map<?, ?> map) {
			if (!map.containsKey("config")) {
				throw new BadRequestException("缺少 config 参数");
			}
			return map.get("config");
		}
		throw new BadRequestException("缺少 config 参数");
	}

	private String normalizeRawConfig(long companyId, Object rawConfig) {
		if (rawConfig == null || (rawConfig instanceof JsonNode jn && jn.isNull())) {
			return "";
		}
		String serialized;
		if (rawConfig instanceof String s) {
			serialized = s.trim();
		} else if (rawConfig instanceof JsonNode jn && jn.isTextual()) {
			serialized = jn.asText("").trim();
		} else {
			try {
				serialized = objectMapper.writeValueAsString(rawConfig);
			} catch (JsonProcessingException ex) {
				throw new BadRequestException("装修配置 JSON 序列化失败");
			}
		}

		if (serialized.isEmpty()) {
			return "";
		}
		if (introImageUploadService != null && companyId > 0L && serialized.contains("data:image")) {
			String processed = introImageUploadService.replaceDataImageUrlsInIntro(serialized, companyId);
			if (processed != null) {
				serialized = processed;
			}
		}
		if (serialized.getBytes(StandardCharsets.UTF_8).length > MAX_CONFIG_BYTES) {
			throw new BadRequestException("PC端装修配置内容超出大小限制");
		}
		return serialized;
	}

	private int countElements(String config) {
		if (!StringUtils.hasText(config)) {
			return 0;
		}
		String trimmed = config.trim();
		if ("[]".equals(trimmed) || "{}".equals(trimmed)) {
			return 0;
		}
		if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
			try {
				JsonNode node = objectMapper.readTree(trimmed);
				if (node == null || node.isNull()) {
					return 0;
				}
				if (node.isArray()) {
					return node.size();
				}
				if (node.isObject()) {
					return node.isEmpty() ? 0 : 1;
				}
			} catch (Exception ignored) {
				// 非 JSON 富文本字符串按 1 个内容块计
			}
		}
		return 1;
	}

	private void requireGoodsExists(long companyId, long goodsId) {
		resolveDefaultItemIdOrThrow(companyId, goodsId);
	}

	private long resolveDefaultItemIdOrThrow(long companyId, long goodsOrItemId) {
		Items sku = resolveDefaultSkuOrNull(companyId, goodsOrItemId);
		if (sku == null) {
			throw new ResourceException("商品不存在");
		}
		return sku.getDefaultItemId() != null && sku.getDefaultItemId() > 0L
				? sku.getDefaultItemId()
				: sku.getItemId();
	}

	private Items resolveDefaultSkuOrNull(long companyId, long goodsOrItemId) {
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsOrItemId, false);
		if (skus != null && !skus.isEmpty()) {
			return pickDefaultSku(companyId, skus);
		}
		Items byItem = itemsRepository.getByItemIdAndCompany(goodsOrItemId, companyId);
		if (byItem == null) {
			return null;
		}
		if (byItem.getGoodsId() != null && byItem.getGoodsId() > 0L) {
			List<Items> siblings =
					itemsRepository.listByCompanyIdAndGoodsId(companyId, byItem.getGoodsId(), false);
			if (siblings != null && !siblings.isEmpty()) {
				return pickDefaultSku(companyId, siblings);
			}
		}
		return byItem;
	}

	private Items pickDefaultSku(long companyId, List<Items> skus) {
		Items chosen = skus.get(0);
		for (Items sku : skus) {
			if (Boolean.TRUE.equals(sku.getIsDefault())) {
				chosen = sku;
				break;
			}
		}
		if (chosen.getDefaultItemId() != null
				&& chosen.getDefaultItemId() > 0L
				&& (chosen.getItemId() == null || chosen.getDefaultItemId().longValue() != chosen.getItemId())) {
			Items defaultSku = itemsRepository.getByItemIdAndCompany(chosen.getDefaultItemId(), companyId);
			if (defaultSku != null) {
				return defaultSku;
			}
		}
		return chosen;
	}

	private static List<Long> parsePositiveIdList(JsonNode node, String field) {
		if (node == null || node.isNull() || !node.isArray() || node.isEmpty()) {
			throw new BadRequestException(field + " 不能为空");
		}
		LinkedHashSet<Long> ids = new LinkedHashSet<>();
		for (JsonNode item : node) {
			long id = parsePositiveLong(item);
			if (id <= 0L) {
				throw new BadRequestException(field + " 参数无效");
			}
			ids.add(id);
		}
		if (ids.isEmpty()) {
			throw new BadRequestException(field + " 不能为空");
		}
		return new ArrayList<>(ids);
	}

	private static long parsePositiveLong(JsonNode node) {
		if (node == null || node.isNull()) {
			return 0L;
		}
		if (node.isNumber()) {
			return node.longValue();
		}
		if (node.isTextual() && StringUtils.hasText(node.asText())) {
			try {
				return Long.parseLong(node.asText().trim());
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}

	private static Map<String, Object> missingProduct(long goodsId) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", goodsId);
		row.put("item_id", null);
		row.put("item_name", "");
		row.put("pic", "");
		row.put("price", null);
		return row;
	}

	private static Map<String, Object> toCompareProduct(Items sku, long requestedId) {
		Map<String, Object> row = new LinkedHashMap<>();
		long goodsId =
				sku.getGoodsId() != null && sku.getGoodsId() > 0L ? sku.getGoodsId() : requestedId;
		row.put("goods_id", goodsId);
		row.put("item_id", sku.getItemId());
		row.put("item_name", sku.getItemName() != null ? sku.getItemName() : "");
		row.put("pic", firstPic(sku.getPics()));
		row.put("price", sku.getPrice());
		return row;
	}

	private static String firstPic(String picsJson) {
		Object resolved = GoodsItemsListRowMapper.resolvePicsForListRow(picsJson);
		if (resolved instanceof List<?> list) {
			for (Object o : list) {
				if (o != null && StringUtils.hasText(o.toString())) {
					return o.toString();
				}
			}
			return "";
		}
		if (resolved instanceof String s && StringUtils.hasText(s)) {
			return s;
		}
		return "";
	}

	private Map<Long, ItemsAttributes> loadAttributeDefs(long companyId, List<Long> attributeIds) {
		Map<Long, ItemsAttributes> out = new LinkedHashMap<>();
		if (itemsAttributesRepository == null || attributeIds.isEmpty()) {
			return out;
		}
		for (ItemsAttributes attr :
				itemsAttributesRepository.listByCompanyAndAttributeIdsIn(companyId, attributeIds)) {
			if (attr.getAttributeId() != null) {
				out.put(attr.getAttributeId(), attr);
			}
		}
		return out;
	}

	private Map<Long, String> loadCategoryNames(
			long companyId, Collection<ItemsAttributes> attrs, Map<Long, Map<String, Object>> assembledMeta) {
		Map<Long, String> out = new HashMap<>();
		for (Map<String, Object> meta : assembledMeta.values()) {
			Object catObj = meta.get("attribute_category_id");
			if (catObj instanceof Number n
					&& n.longValue() > 0L
					&& meta.get("attribute_category_name") != null) {
				out.put(n.longValue(), meta.get("attribute_category_name").toString());
			}
		}
		if (itemsAttributeCategoriesRepository == null) {
			return out;
		}
		Set<Long> missing = new LinkedHashSet<>();
		for (ItemsAttributes attr : attrs) {
			Long catId = attr.getAttributeCategoryId();
			if (catId != null && catId > 0L && !out.containsKey(catId)) {
				missing.add(catId);
			}
		}
		if (missing.isEmpty()) {
			return out;
		}
		for (ItemsAttributeCategories cat :
				itemsAttributeCategoriesRepository.listByCompanyAndIds(companyId, missing)) {
			if (cat.getAttributeCategoryId() != null) {
				out.put(cat.getAttributeCategoryId(), cat.getCategoryName());
			}
		}
		return out;
	}
}
