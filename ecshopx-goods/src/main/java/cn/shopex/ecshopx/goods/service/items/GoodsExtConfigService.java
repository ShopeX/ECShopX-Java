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

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.goods.domain.GoodsExtConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository.ExtPatch;
import cn.shopex.ecshopx.goods.support.ItemLangShardJdbc;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 商品 SPU 扩展配置领域服务（{@code goods_ext_config}）：统一管理 {@code url_key}、
 * {@code item_descriptions}、{@code selling_points} 与 {@code share_pic/share_title/share_desc}
 * 的三态校验、读写与富化。
 */
@Service
public class GoodsExtConfigService {

	public static final int ITEM_DESCRIPTIONS_MAX_SIZE = 20;
	public static final int ITEM_DESCRIPTION_PIC_MAX_LEN = 1024;
	public static final int ITEM_DESCRIPTION_DESC_MAX_LEN = 500;
	public static final int SHARE_PIC_MAX_LEN = 500;
	public static final int SHARE_TITLE_MAX_LEN = 255;
	public static final int SHARE_DESC_MAX_LEN = 500;
	public static final int SELLING_POINTS_MAX_SIZE = 10;
	public static final int SELLING_POINT_MAX_LEN = 100;

	private static final String LANG_TABLE = "goods_ext_config";
	private static final String LANG_FIELD_SELLING_POINTS = "selling_points";

	private final GoodsExtConfigRepository repository;
	private final ObjectMapper objectMapper;
	private final ItemLangShardJdbc itemLangShardJdbc;
	private final LangueProperties langueProperties;

	public GoodsExtConfigService(GoodsExtConfigRepository repository, ObjectMapper objectMapper) {
		this(repository, objectMapper, null, null);
	}

	@Autowired
	public GoodsExtConfigService(
			GoodsExtConfigRepository repository,
			ObjectMapper objectMapper,
			@Autowired(required = false) ItemLangShardJdbc itemLangShardJdbc,
			@Autowired(required = false) LangueProperties langueProperties) {
		this.repository = repository;
		this.objectMapper = objectMapper;
		this.itemLangShardJdbc = itemLangShardJdbc;
		this.langueProperties = langueProperties;
	}

	/**
	 * 解析并校验请求参数中的 5 个扩展字段（三态语义：未传键保留原值、传空显式清空、传非空校验写入）。
	 * 非自营平台商品（店铺商品 / 供应商商品）一律忽略并返回 {@code null}。
	 */
	public ExtPatch preparePatchOrThrow(Map<String, Object> params) {
		if (params == null || !ItemsUrlKeyValidator.isSelfOperatedPlatformGoods(params)) {
			return null;
		}
		ItemsUrlKeyValidator.SaveAction urlKeyAction = ItemsUrlKeyValidator.resolveSaveAction(params);
		boolean touchUrlKey = urlKeyAction.mode() != ItemsUrlKeyValidator.SaveMode.UNCHANGED;
		String urlKey =
				urlKeyAction.mode() == ItemsUrlKeyValidator.SaveMode.SET ? urlKeyAction.urlKey() : null;

		boolean touchDesc = params.containsKey("item_descriptions");
		String descJson = touchDesc ? parseAndValidateItemDescriptions(params.get("item_descriptions")) : null;

		boolean touchSharePic = params.containsKey("share_pic");
		String sharePic =
				touchSharePic
						? validateOptionalText(params.get("share_pic"), SHARE_PIC_MAX_LEN, "分享图片地址")
						: null;

		boolean touchShareTitle = params.containsKey("share_title");
		String shareTitle =
				touchShareTitle
						? validateOptionalText(params.get("share_title"), SHARE_TITLE_MAX_LEN, "分享标题")
						: null;

		boolean touchShareDesc = params.containsKey("share_desc");
		String shareDesc =
				touchShareDesc
						? validateOptionalText(params.get("share_desc"), SHARE_DESC_MAX_LEN, "分享描述")
						: null;

		boolean touchSellingPoints = params.containsKey("selling_points");
		String sellingPointsJson =
				touchSellingPoints ? parseAndValidateSellingPoints(params.get("selling_points")) : null;

		ExtPatch patch =
				new ExtPatch(
						touchUrlKey,
						urlKey,
						touchDesc,
						descJson,
						touchSharePic,
						sharePic,
						touchShareTitle,
						shareTitle,
						touchShareDesc,
						shareDesc,
						touchSellingPoints,
						sellingPointsJson);
		return patch.hasAnyTouch() ? patch : null;
	}

	public void assertUrlKeyUniqueBeforeSave(long companyId, ExtPatch patch, long excludeGoodsId) {
		if (patch == null || !patch.touchUrlKey() || !StringUtils.hasText(patch.urlKey())) {
			return;
		}
		if (repository.existsUrlKeyExcludingGoods(companyId, patch.urlKey(), excludeGoodsId)) {
			throw new ResourceException("商品URL别名已存在: " + patch.urlKey());
		}
	}

	public void applyPreparedPatch(long companyId, long goodsId, ExtPatch patch) {
		applyPreparedPatch(companyId, goodsId, patch, null);
	}

	public void applyPreparedPatch(long companyId, long goodsId, ExtPatch patch, String requestLang) {
		if (companyId <= 0L || goodsId <= 0L || patch == null || !patch.hasAnyTouch()) {
			return;
		}
		assertUrlKeyUniqueBeforeSave(companyId, patch, goodsId);
		boolean writeDefaultSellingPoints = !patch.touchSellingPoints() || isDefaultLang(requestLang);
		ExtPatch toWrite = writeDefaultSellingPoints ? patch : patch.withoutSellingPointsTouch();
		if (toWrite.hasAnyTouch()) {
			repository.upsertPatch(companyId, goodsId, toWrite);
		}
		if (patch.touchSellingPoints()) {
			writeSellingPointsLang(companyId, goodsId, requestLang, patch.sellingPointsJson());
		}
	}

	public void deleteByCompanyAndGoodsId(long companyId, long goodsId) {
		repository.deleteByCompanyAndGoodsId(companyId, goodsId);
		if (itemLangShardJdbc != null && goodsId > 0L) {
			itemLangShardJdbc.deleteByTableModuleDataIds(LANG_TABLE, LANG_TABLE, List.of(goodsId));
		}
	}

	public Long findGoodsIdByUrlKey(long companyId, String normalizedSlug) {
		return repository.findGoodsIdByCompanyAndUrlKey(companyId, normalizedSlug);
	}

	public Map<Long, String> mapUrlKeyByGoodsIds(long companyId, Collection<Long> goodsIds) {
		return repository.mapUrlKeyByCompanyAndGoodsIds(companyId, goodsIds);
	}

	/**
	 * 管理端详情与 C 端详情统一挂载扩展配置字段：
	 * {@code url_key} 按「无值不下发键」输出；{@code item_descriptions} 恒为数组（缺省 {@code []}）；
	 * {@code share_pic}/{@code share_title}/{@code share_desc} 恒为字符串（缺省 {@code ""}）；
	 * {@code selling_points} 恒为数组（缺省 {@code []}），按当前请求语言覆盖。
	 */
	public void enrichDetail(long companyId, long goodsId, Map<String, Object> detail) {
		enrichDetail(companyId, goodsId, detail, currentRequestLang());
	}

	public void enrichDetail(long companyId, long goodsId, Map<String, Object> detail, String lang) {
		if (detail == null || companyId <= 0L) {
			return;
		}
		GoodsExtConfig ext = goodsId > 0L ? repository.findByCompanyAndGoodsId(companyId, goodsId) : null;
		if (ext != null && StringUtils.hasText(ext.getUrlKey())) {
			detail.put("url_key", ext.getUrlKey().trim());
		}
		detail.put(
				"item_descriptions",
				decodeItemDescriptionsForResponse(ext != null ? ext.getItemDescriptions() : null));
		detail.put(
				"selling_points",
				resolveSellingPointsForResponse(
						companyId, goodsId, ext != null ? ext.getSellingPoints() : null, lang));
		detail.put("share_pic", ext != null && ext.getSharePic() != null ? ext.getSharePic() : "");
		detail.put("share_title", ext != null && ext.getShareTitle() != null ? ext.getShareTitle() : "");
		detail.put("share_desc", ext != null && ext.getShareDesc() != null ? ext.getShareDesc() : "");
	}

	/** 列表/批量行轻量挂载 {@code url_key}（仅非空时下发，不读取描述大字段）。 */
	public void enrichListUrlKeys(long companyId, List<Map<String, Object>> rows) {
		if (companyId <= 0L || rows == null || rows.isEmpty()) {
			return;
		}
		Set<Long> goodsIds = new LinkedHashSet<>();
		for (Map<String, Object> row : rows) {
			if (row == null || isSupplierRow(row)) {
				continue;
			}
			long gid = resolveRowGoodsId(row);
			if (gid > 0L) {
				goodsIds.add(gid);
			}
		}
		if (goodsIds.isEmpty()) {
			return;
		}
		Map<Long, String> urlKeyMap = repository.mapUrlKeyByCompanyAndGoodsIds(companyId, goodsIds);
		if (urlKeyMap.isEmpty()) {
			return;
		}
		for (Map<String, Object> row : rows) {
			if (row == null || isSupplierRow(row)) {
				continue;
			}
			long gid = resolveRowGoodsId(row);
			String urlKey = urlKeyMap.get(gid);
			if (StringUtils.hasText(urlKey)) {
				row.put("url_key", urlKey);
			}
		}
	}

	/**
	 * C 端列表行挂载 {@code selling_points}（恒为数组；供应商行跳过）。
	 * 非默认语优先读多语言分表，空值回落默认语文案。
	 */
	public void enrichListSellingPoints(long companyId, List<Map<String, Object>> rows, String lang) {
		if (companyId <= 0L || rows == null || rows.isEmpty()) {
			return;
		}
		Set<Long> goodsIds = new LinkedHashSet<>();
		for (Map<String, Object> row : rows) {
			if (row == null || isSupplierRow(row)) {
				continue;
			}
			long gid = resolveRowGoodsId(row);
			if (gid > 0L) {
				goodsIds.add(gid);
			}
		}
		Map<Long, String> defaultMap =
				goodsIds.isEmpty()
						? Map.of()
						: repository.mapSellingPointsByCompanyAndGoodsIds(companyId, goodsIds);
		Map<Long, String> langMap = loadSellingPointsLangMap(companyId, goodsIds, lang);
		for (Map<String, Object> row : rows) {
			if (row == null || isSupplierRow(row)) {
				continue;
			}
			long gid = resolveRowGoodsId(row);
			String langJson = langMap.get(gid);
			String json = StringUtils.hasText(langJson) ? langJson : defaultMap.get(gid);
			row.put("selling_points", decodeSellingPointsForResponse(json));
		}
	}

	/** C 端 {@code /goods/shareinfo} 补充分享配置与可选 {@code url_key}。 */
	public void enrichSharePayload(long companyId, Items row, Map<String, Object> out) {
		if (row == null || out == null || companyId <= 0L) {
			return;
		}
		long goodsId = resolveEntityGoodsId(row);
		GoodsExtConfig ext = goodsId > 0L ? repository.findByCompanyAndGoodsId(companyId, goodsId) : null;
		out.put("share_pic", ext != null && ext.getSharePic() != null ? ext.getSharePic() : "");
		out.put("share_title", ext != null && ext.getShareTitle() != null ? ext.getShareTitle() : "");
		out.put("share_desc", ext != null && ext.getShareDesc() != null ? ext.getShareDesc() : "");
		if (ext != null && StringUtils.hasText(ext.getUrlKey())) {
			out.put("url_key", ext.getUrlKey().trim());
		}
	}

	private String parseAndValidateItemDescriptions(Object raw) {
		if (raw == null) {
			return null;
		}
		List<?> rawList;
		if (raw instanceof Collection<?> c) {
			rawList = List.copyOf(c);
		} else if (raw instanceof String s) {
			String trimmed = s.trim();
			if (trimmed.isEmpty()) {
				return null;
			}
			try {
				rawList = objectMapper.readValue(trimmed, new TypeReference<List<Object>>() {});
			} catch (Exception ex) {
				throw new ResourceException("商品描述格式不正确");
			}
		} else {
			throw new ResourceException("商品描述格式不正确");
		}
		if (rawList == null || rawList.isEmpty()) {
			return null;
		}
		if (rawList.size() > ITEM_DESCRIPTIONS_MAX_SIZE) {
			throw new ResourceException("商品描述最多添加" + ITEM_DESCRIPTIONS_MAX_SIZE + "条");
		}
		List<Map<String, String>> normalized = new ArrayList<>(rawList.size());
		for (Object el : rawList) {
			if (!(el instanceof Map<?, ?> m)) {
				throw new ResourceException("商品描述格式不正确");
			}
			String pic = m.get("pic") != null ? m.get("pic").toString().trim() : "";
			String desc = m.get("desc") != null ? m.get("desc").toString().trim() : "";
			if (pic.isEmpty() && desc.isEmpty()) {
				throw new ResourceException("商品描述图片和文案不能同时为空");
			}
			if (pic.length() > ITEM_DESCRIPTION_PIC_MAX_LEN) {
				throw new ResourceException("商品描述图片地址长度不能超过" + ITEM_DESCRIPTION_PIC_MAX_LEN + "个字符");
			}
			if (desc.length() > ITEM_DESCRIPTION_DESC_MAX_LEN) {
				throw new ResourceException("单条商品描述不能超过" + ITEM_DESCRIPTION_DESC_MAX_LEN + "个字符");
			}
			Map<String, String> cleanRow = new LinkedHashMap<>();
			cleanRow.put("pic", pic);
			cleanRow.put("desc", desc);
			normalized.add(cleanRow);
		}
		try {
			return objectMapper.writeValueAsString(normalized);
		} catch (JsonProcessingException ex) {
			throw new ResourceException("商品描述格式不正确");
		}
	}

	private String parseAndValidateSellingPoints(Object raw) {
		if (raw == null) {
			return null;
		}
		List<?> rawList;
		if (raw instanceof Collection<?> c) {
			rawList = List.copyOf(c);
		} else if (raw instanceof String s) {
			String trimmed = s.trim();
			if (trimmed.isEmpty()) {
				return null;
			}
			try {
				rawList = objectMapper.readValue(trimmed, new TypeReference<List<Object>>() {});
			} catch (Exception ex) {
				throw new ResourceException("商品卖点格式不正确");
			}
		} else {
			throw new ResourceException("商品卖点格式不正确");
		}
		if (rawList == null || rawList.isEmpty()) {
			return null;
		}
		if (rawList.size() > SELLING_POINTS_MAX_SIZE) {
			throw new ResourceException("商品卖点最多添加" + SELLING_POINTS_MAX_SIZE + "条");
		}
		List<String> normalized = new ArrayList<>(rawList.size());
		for (Object el : rawList) {
			if (!(el instanceof String text)) {
				throw new ResourceException("商品卖点格式不正确");
			}
			String point = text.trim();
			if (point.isEmpty()) {
				throw new ResourceException("商品卖点不能为空");
			}
			if (point.length() > SELLING_POINT_MAX_LEN) {
				throw new ResourceException("单条商品卖点不能超过" + SELLING_POINT_MAX_LEN + "个字符");
			}
			normalized.add(point);
		}
		try {
			return objectMapper.writeValueAsString(normalized);
		} catch (JsonProcessingException ex) {
			throw new ResourceException("商品卖点格式不正确");
		}
	}

	private List<String> resolveSellingPointsForResponse(
			long companyId, long goodsId, String defaultJson, String lang) {
		String json = defaultJson;
		if (goodsId > 0L && !isDefaultLang(lang)) {
			String langJson = loadSellingPointsLangValue(companyId, goodsId, lang);
			if (StringUtils.hasText(langJson)) {
				json = langJson;
			}
		}
		return decodeSellingPointsForResponse(json);
	}

	private List<String> decodeSellingPointsForResponse(String rawJson) {
		if (!StringUtils.hasText(rawJson)) {
			return List.of();
		}
		try {
			List<String> parsed = objectMapper.readValue(rawJson.trim(), new TypeReference<List<String>>() {});
			if (parsed == null || parsed.isEmpty()) {
				return List.of();
			}
			List<String> out = new ArrayList<>(parsed.size());
			for (String item : parsed) {
				if (StringUtils.hasText(item)) {
					out.add(item.trim());
				}
			}
			return out;
		} catch (Exception ignored) {
			return List.of();
		}
	}

	private void writeSellingPointsLang(long companyId, long goodsId, String requestLang, String json) {
		if (itemLangShardJdbc == null || goodsId <= 0L) {
			return;
		}
		String lang = resolveLangTag(requestLang);
		itemLangShardJdbc.upsert(
				companyId,
				goodsId,
				lang,
				LANG_TABLE,
				LANG_TABLE,
				LANG_FIELD_SELLING_POINTS,
				json == null ? "" : json);
	}

	private Map<Long, String> loadSellingPointsLangMap(
			long companyId, Collection<Long> goodsIds, String lang) {
		if (itemLangShardJdbc == null
				|| goodsIds == null
				|| goodsIds.isEmpty()
				|| isDefaultLang(lang)) {
			return Map.of();
		}
		try {
			List<Map<String, Object>> rows =
					itemLangShardJdbc.listFieldRows(
							companyId,
							resolveLangTag(lang),
							LANG_TABLE,
							LANG_TABLE,
							goodsIds,
							List.of(LANG_FIELD_SELLING_POINTS));
			if (rows == null || rows.isEmpty()) {
				return Map.of();
			}
			Map<Long, String> out = new LinkedHashMap<>();
			for (Map<String, Object> row : rows) {
				long dataId = parsePositiveLong(row.get("data_id"));
				Object raw = row.get("attribute_value");
				if (dataId > 0L && raw != null && StringUtils.hasText(raw.toString())) {
					out.put(dataId, raw.toString());
				}
			}
			return out;
		} catch (Exception ignored) {
			return Map.of();
		}
	}

	private String loadSellingPointsLangValue(long companyId, long goodsId, String lang) {
		Map<Long, String> map = loadSellingPointsLangMap(companyId, List.of(goodsId), lang);
		return map.get(goodsId);
	}

	private boolean isDefaultLang(String lang) {
		if (langueProperties == null) {
			return true;
		}
		return langueProperties.isDefaultLang(resolveLangTag(lang));
	}

	private String resolveLangTag(String lang) {
		if (langueProperties == null) {
			return StringUtils.hasText(lang) ? lang.trim() : "zh-CN";
		}
		if (StringUtils.hasText(lang)) {
			return langueProperties.resolveToSupportedTag(lang);
		}
		return currentRequestLang();
	}

	private String currentRequestLang() {
		if (langueProperties == null) {
			return "zh-CN";
		}
		return RequestLangTag.current(langueProperties);
	}

	private List<Map<String, Object>> decodeItemDescriptionsForResponse(String rawJson) {
		if (!StringUtils.hasText(rawJson)) {
			return List.of();
		}
		try {
			List<Map<String, Object>> parsed =
					objectMapper.readValue(rawJson.trim(), new TypeReference<List<Map<String, Object>>>() {});
			return parsed != null ? parsed : List.of();
		} catch (Exception ignored) {
			return List.of();
		}
	}

	private static String validateOptionalText(Object raw, int maxLen, String label) {
		if (raw == null) {
			return null;
		}
		String trimmed = raw.toString().trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		if (trimmed.length() > maxLen) {
			throw new ResourceException(label + "长度不能超过" + maxLen + "个字符");
		}
		return trimmed;
	}

	private static boolean isSupplierRow(Map<String, Object> row) {
		return parsePositiveLong(row.get("supplier_id")) > 0L
				|| "supplier".equalsIgnoreCase(String.valueOf(row.get("item_holder")));
	}

	private static long resolveRowGoodsId(Map<String, Object> row) {
		long gid = parsePositiveLong(row.get("goods_id"));
		if (gid > 0L) {
			return gid;
		}
		long defId = parsePositiveLong(row.get("default_item_id"));
		if (defId > 0L) {
			return defId;
		}
		return parsePositiveLong(row.get("item_id"));
	}

	public static long resolveEntityGoodsId(Items row) {
		if (row == null) {
			return 0L;
		}
		if (row.getGoodsId() != null && row.getGoodsId() > 0L) {
			return row.getGoodsId();
		}
		if (row.getDefaultItemId() != null && row.getDefaultItemId() > 0L) {
			return row.getDefaultItemId();
		}
		return row.getItemId() != null ? row.getItemId() : 0L;
	}

	private static long parsePositiveLong(Object raw) {
		if (raw instanceof Number n) {
			return Math.max(0L, n.longValue());
		}
		if (raw != null) {
			String s = raw.toString().trim();
			if (!s.isEmpty()) {
				try {
					return Math.max(0L, Long.parseLong(s));
				} catch (NumberFormatException ignored) {
					return 0L;
				}
			}
		}
		return 0L;
	}
}
