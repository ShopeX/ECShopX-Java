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

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 商品 URL 别名（{@code goods_ext_config.url_key}）校验与三态写入语义解析。
 *
 * <ul>
 *   <li>格式：{@code ^(?!\d+$)[a-z0-9]+(-[a-z0-9]+)*$}，长度 {@code 1..100}（禁止纯数字、首尾或连续连字符、大写字母）。</li>
 *   <li>范围：仅自营平台商品（{@code distributor_id == 0} 且 {@code supplier_id == 0} 且非供应商操作员）生效；店铺商品与供应商商品一律忽略。</li>
 *   <li>三态：未传 {@code url_key} 键保持原值（{@link SaveMode#UNCHANGED}）；传 {@code null}/空串清空为 {@code NULL}（{@link SaveMode#CLEAR}）；传非空串校验并设置（{@link SaveMode#SET}）。</li>
 * </ul>
 */
public final class ItemsUrlKeyValidator {

	public static final int MAX_LENGTH = 100;

	public static final Pattern SLUG_PATTERN = Pattern.compile("^(?!\\d+$)[a-z0-9]+(-[a-z0-9]+)*$");

	public enum SaveMode {
		UNCHANGED,
		CLEAR,
		SET
	}

	public record SaveAction(SaveMode mode, String urlKey) {
		public static final SaveAction UNCHANGED = new SaveAction(SaveMode.UNCHANGED, null);
		public static final SaveAction CLEAR = new SaveAction(SaveMode.CLEAR, null);
	}

	private ItemsUrlKeyValidator() {}

	public static SaveAction resolveSaveAction(Map<String, Object> params) {
		if (params == null || !isSelfOperatedPlatformGoods(params)) {
			return SaveAction.UNCHANGED;
		}
		if (!params.containsKey("url_key")) {
			return SaveAction.UNCHANGED;
		}
		Object rawObj = params.get("url_key");
		if (rawObj == null) {
			return SaveAction.CLEAR;
		}
		String trimmed = rawObj.toString().trim();
		if (trimmed.isEmpty()) {
			return SaveAction.CLEAR;
		}
		validateForSaveOrThrow(trimmed);
		return new SaveAction(SaveMode.SET, trimmed);
	}

	public static void validateForSaveOrThrow(String slug) {
		if (slug == null || slug.isEmpty()) {
			return;
		}
		if (slug.length() > MAX_LENGTH) {
			throw new ResourceException("商品URL别名长度不能超过" + MAX_LENGTH + "个字符");
		}
		if (!SLUG_PATTERN.matcher(slug).matches()) {
			throw new ResourceException("商品URL别名仅允许小写字母、数字和单个连字符(-)，不能以连字符开头或结尾，且不能为纯数字");
		}
		if (ItemsUrlKeyReservedWords.isReserved(slug)) {
			throw new ResourceException("商品URL别名为系统保留词，请更换: " + slug);
		}
	}

	/**
	 * C 端路径段查询归一化：{@code trim + toLowerCase}，若不符合合法 slug 格式或命中保留词则返回 {@code null}（不查库）。
	 */
	public static String normalizeForLookupOrNull(String rawSlug) {
		if (rawSlug == null) {
			return null;
		}
		String normalized = rawSlug.trim().toLowerCase(Locale.ROOT);
		if (normalized.isEmpty() || normalized.length() > MAX_LENGTH) {
			return null;
		}
		if (ItemsUrlKeyReservedWords.isReserved(normalized)) {
			return null;
		}
		if (!SLUG_PATTERN.matcher(normalized).matches()) {
			return null;
		}
		return normalized;
	}

	public static boolean isSelfOperatedPlatformGoods(Map<String, Object> params) {
		if (params == null) {
			return false;
		}
		if (parsePositiveLong(params.get("distributor_id")) > 0L) {
			return false;
		}
		if (parsePositiveLong(params.get("supplier_id")) > 0L) {
			return false;
		}
		Object opType = params.get("operator_type");
		return opType == null || !"supplier".equalsIgnoreCase(opType.toString().trim());
	}

	private static long parsePositiveLong(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return Math.max(0L, n.longValue());
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Math.max(0L, Long.parseLong(s));
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}
}
