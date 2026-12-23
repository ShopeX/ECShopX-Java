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
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 商品 PC 端装修挂件协议校验与清洗器（支持 7 类核心挂件及容量边界防护）。
 */
@Component
public class GoodsPcDecorationValidator {

	public static final int MAX_WIDGETS_COUNT = 30;
	public static final int MAX_WIDGETS_JSON_BYTES = 262_144;
	public static final int MAX_COMPARE_GOODS_COUNT = 6;
	public static final int MAX_COMPARE_ROWS_COUNT = 50;
	public static final int MAX_HOTZONES_COUNT = 30;
	public static final int MAX_URL_LENGTH = 2048;

	public static final String TYPE_EXTERNAL_PAGE = "external_page";
	public static final String TYPE_RICH_TEXT = "rich_text";
	public static final String TYPE_GOODS_COMPARE = "goods_compare";
	public static final String TYPE_FAQ = "faq";
	public static final String TYPE_HOTZONE_IMAGE = "hotzone_image";
	public static final String TYPE_ITEM_PARAMS = "item_params";
	public static final String TYPE_TRADE_RATE = "trade_rate";

	public static final Set<String> SUPPORTED_TYPES =
			Set.of(
					TYPE_EXTERNAL_PAGE,
					TYPE_RICH_TEXT,
					TYPE_GOODS_COMPARE,
					TYPE_FAQ,
					TYPE_HOTZONE_IMAGE,
					TYPE_ITEM_PARAMS,
					TYPE_TRADE_RATE);

	public record ValidatedWidgets(
			List<Map<String, Object>> widgets, String json, int count) {}

	private final ObjectMapper objectMapper;
	private final IntroHtmlDataImageUploadService introImageUploadService;

	public GoodsPcDecorationValidator(
			ObjectMapper objectMapper,
			IntroHtmlDataImageUploadService introImageUploadService) {
		this.objectMapper = objectMapper;
		this.introImageUploadService = introImageUploadService;
	}

	public ValidatedWidgets validateAndNormalize(long companyId, Object rawWidgets) {
		List<?> rawList = parseRawWidgetsList(rawWidgets);
		if (rawList.isEmpty()) {
			return new ValidatedWidgets(List.of(), "[]", 0);
		}
		if (rawList.size() > MAX_WIDGETS_COUNT) {
			throw new BadRequestException("PC端装修挂件数量不能超过" + MAX_WIDGETS_COUNT + "个");
		}

		List<Map<String, Object>> normalized = new ArrayList<>(rawList.size());
		Set<String> usedIds = new LinkedHashSet<>();

		for (int i = 0; i < rawList.size(); i++) {
			Object item = rawList.get(i);
			if (!(item instanceof Map<?, ?> m)) {
				throw new BadRequestException("挂件配置项格式无效（第" + (i + 1) + "项）");
			}
			String type = trimStr(m.get("type"));
			if (!StringUtils.hasText(type) || !SUPPORTED_TYPES.contains(type)) {
				throw new BadRequestException("不支持的挂件类型: " + type);
			}

			String id = resolveUniqueWidgetId(trimStr(m.get("id")), i + 1, usedIds);
			String title = m.get("title") != null ? m.get("title").toString().trim() : "";
			if (title.length() > 100) {
				throw new BadRequestException("挂件标题不能超过100个字符");
			}
			boolean visible = parseBooleanDefaultTrue(m.get("visible"));
			Map<String, Object> config = toMutableMap(m.get("config"));
			Map<String, Object> rawData = toMutableMap(m.get("data"));
			Map<String, Object> cleanData = validateWidgetDataByType(companyId, type, rawData, i + 1);

			Map<String, Object> cleanWidget = new LinkedHashMap<>();
			cleanWidget.put("id", id);
			cleanWidget.put("type", type);
			cleanWidget.put("title", title);
			cleanWidget.put("visible", visible);
			cleanWidget.put("config", config);
			cleanWidget.put("data", cleanData);
			normalized.add(cleanWidget);
		}

		String json;
		try {
			json = objectMapper.writeValueAsString(normalized);
		} catch (JsonProcessingException ex) {
			throw new BadRequestException("挂件配置序列化失败");
		}
		if (json.getBytes(StandardCharsets.UTF_8).length > MAX_WIDGETS_JSON_BYTES) {
			throw new BadRequestException("PC端装修配置内容超出256KB上限，请精简富文本或挂件内容");
		}
		return new ValidatedWidgets(normalized, json, normalized.size());
	}

	private List<?> parseRawWidgetsList(Object rawWidgets) {
		if (rawWidgets == null) {
			return List.of();
		}
		if (rawWidgets instanceof Collection<?> c) {
			return List.copyOf(c);
		}
		if (rawWidgets instanceof String s) {
			String trimmed = s.trim();
			if (trimmed.isEmpty()) {
				return List.of();
			}
			try {
				List<Object> parsed =
						objectMapper.readValue(trimmed, new TypeReference<List<Object>>() {});
				return parsed != null ? parsed : List.of();
			} catch (Exception ex) {
				throw new BadRequestException("widgets 参数格式无效，须为 JSON 数组");
			}
		}
		throw new BadRequestException("widgets 参数格式无效，须为数组");
	}

	private Map<String, Object> validateWidgetDataByType(
			long companyId, String type, Map<String, Object> data, int index) {
		return switch (type) {
			case TYPE_EXTERNAL_PAGE -> validateExternalPage(data, index);
			case TYPE_RICH_TEXT -> validateRichText(companyId, data);
			case TYPE_GOODS_COMPARE -> validateGoodsCompare(data, index);
			case TYPE_HOTZONE_IMAGE -> validateHotzoneImage(data, index);
			case TYPE_FAQ, TYPE_ITEM_PARAMS, TYPE_TRADE_RATE -> new LinkedHashMap<>();
			default -> throw new BadRequestException("不支持的挂件类型: " + type);
		};
	}

	private static Map<String, Object> validateExternalPage(Map<String, Object> data, int index) {
		String url = trimStr(data.get("url"));
		if (!StringUtils.hasText(url)) {
			throw new BadRequestException("第" + index + "个挂件（外部静态页面）缺少页面地址 url");
		}
		if (url.length() > MAX_URL_LENGTH || !isHttpOrHttps(url)) {
			throw new BadRequestException("外部静态页面地址须以 http:// 或 https:// 开头且不超过2048字符");
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("url", url);
		return out;
	}

	private Map<String, Object> validateRichText(long companyId, Map<String, Object> data) {
		String content = data.get("content") != null ? data.get("content").toString() : "";
		if (StringUtils.hasText(content) && introImageUploadService != null && companyId > 0L) {
			String processed = introImageUploadService.replaceDataImageUrlsInIntro(content, companyId);
			if (processed != null) {
				content = processed;
			}
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("content", content);
		return out;
	}

	private static Map<String, Object> validateGoodsCompare(Map<String, Object> data, int index) {
		Object rawGoodsIds = data.get("goods_ids");
		List<Long> goodsIds = new ArrayList<>();
		if (rawGoodsIds instanceof Collection<?> c) {
			Set<Long> unique = new LinkedHashSet<>();
			for (Object o : c) {
				long gid = parsePositiveLong(o);
				if (gid <= 0L) {
					throw new BadRequestException("第" + index + "个挂件（商品对比）存在无效商品ID");
				}
				unique.add(gid);
			}
			goodsIds.addAll(unique);
		}
		if (goodsIds.isEmpty()) {
			throw new BadRequestException("第" + index + "个挂件（商品对比）至少需选择1个对比商品");
		}
		if (goodsIds.size() > MAX_COMPARE_GOODS_COUNT) {
			throw new BadRequestException("商品对比最多支持选择" + MAX_COMPARE_GOODS_COUNT + "个商品");
		}

		List<Map<String, Object>> cleanRows = new ArrayList<>();
		Object rawRows = data.get("rows");
		if (rawRows instanceof Collection<?> rc) {
			if (rc.size() > MAX_COMPARE_ROWS_COUNT) {
				throw new BadRequestException("商品对比项不能超过" + MAX_COMPARE_ROWS_COUNT + "行");
			}
			for (Object rObj : rc) {
				if (!(rObj instanceof Map<?, ?> rm)) {
					throw new BadRequestException("商品对比行格式无效");
				}
				String label = trimStr(rm.get("label"));
				if (!StringUtils.hasText(label)) {
					throw new BadRequestException("商品对比项名称不能为空");
				}
				Map<String, String> values = new LinkedHashMap<>();
				Object vObj = rm.get("values");
				if (vObj instanceof Map<?, ?> vm) {
					for (Map.Entry<?, ?> e : vm.entrySet()) {
						if (e.getKey() != null) {
							values.put(
									e.getKey().toString().trim(),
									e.getValue() != null ? e.getValue().toString() : "");
						}
					}
				}
				Map<String, Object> cleanRow = new LinkedHashMap<>();
				cleanRow.put("label", label);
				cleanRow.put("values", values);
				cleanRows.add(cleanRow);
			}
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_ids", goodsIds);
		out.put("rows", cleanRows);
		return out;
	}

	private static Map<String, Object> validateHotzoneImage(Map<String, Object> data, int index) {
		String imgUrl = trimStr(data.get("img_url"));
		if (!StringUtils.hasText(imgUrl) || imgUrl.length() > MAX_URL_LENGTH) {
			throw new BadRequestException("第" + index + "个挂件（热区图）必须配置有效图片地址 img_url");
		}
		List<Map<String, Object>> cleanZones = new ArrayList<>();
		Object rawZones = data.get("zones");
		if (rawZones instanceof Collection<?> zc) {
			if (zc.size() > MAX_HOTZONES_COUNT) {
				throw new BadRequestException("单张热区图最多配置" + MAX_HOTZONES_COUNT + "个热区");
			}
			for (Object zObj : zc) {
				if (!(zObj instanceof Map<?, ?> zm)) {
					throw new BadRequestException("热区坐标格式无效");
				}
				double x = parseCoordinate(zm.get("x"), "x");
				double y = parseCoordinate(zm.get("y"), "y");
				double w = parseCoordinate(zm.get("w"), "w");
				double h = parseCoordinate(zm.get("h"), "h");
				if (w <= 0 || h <= 0 || x + w > 100.0001 || y + h > 100.0001) {
					throw new BadRequestException("热区位置或宽高超出有效百分比范围(0~100)");
				}
				String linkUrl = trimStr(zm.get("link_url"));
				if (linkUrl.length() > MAX_URL_LENGTH) {
					throw new BadRequestException("热区跳转地址长度超出限制");
				}
				Map<String, Object> cz = new LinkedHashMap<>();
				cz.put("x", x);
				cz.put("y", y);
				cz.put("w", w);
				cz.put("h", h);
				cz.put("link_url", linkUrl);
				cz.put("open_in_new_tab", parseBooleanDefaultTrue(zm.get("open_in_new_tab")));
				if (zm.get("link_type") != null) {
					cz.put("link_type", trimStr(zm.get("link_type")));
				}
				cleanZones.add(cz);
			}
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("img_url", imgUrl);
		out.put("zones", cleanZones);
		return out;
	}

	private static String resolveUniqueWidgetId(String rawId, int seq, Set<String> usedIds) {
		String candidate = StringUtils.hasText(rawId) ? rawId : "w_" + seq;
		if (candidate.length() > 64) {
			candidate = candidate.substring(0, 64);
		}
		if (!usedIds.add(candidate)) {
			String dedup = candidate + "_" + seq;
			usedIds.add(dedup);
			return dedup;
		}
		return candidate;
	}

	private static double parseCoordinate(Object raw, String field) {
		if (raw == null) {
			throw new BadRequestException("热区缺少坐标字段: " + field);
		}
		double val;
		try {
			val = raw instanceof Number n ? n.doubleValue() : Double.parseDouble(raw.toString().trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("热区坐标须为数字: " + field);
		}
		if (Double.isNaN(val) || Double.isInfinite(val) || val < 0 || val > 100) {
			throw new BadRequestException("热区坐标须在 0~100 范围内: " + field);
		}
		return val;
	}

	private static boolean isHttpOrHttps(String url) {
		String lower = url.toLowerCase();
		return lower.startsWith("https://") || lower.startsWith("http://");
	}

	private static boolean parseBooleanDefaultTrue(Object raw) {
		if (raw == null) {
			return true;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		String s = raw.toString().trim();
		return !"false".equalsIgnoreCase(s) && !"0".equals(s);
	}

	private static Map<String, Object> toMutableMap(Object raw) {
		Map<String, Object> out = new LinkedHashMap<>();
		if (raw instanceof Map<?, ?> m) {
			for (Map.Entry<?, ?> e : m.entrySet()) {
				if (e.getKey() != null) {
					out.put(e.getKey().toString(), e.getValue());
				}
			}
		}
		return out;
	}

	private static long parsePositiveLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw != null) {
			try {
				return Long.parseLong(raw.toString().trim());
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}

	private static String trimStr(Object raw) {
		return raw == null ? "" : raw.toString().trim();
	}
}
