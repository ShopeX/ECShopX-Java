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
import cn.shopex.ecshopx.goods.service.items.ItemsUrlKeyReservedWords;
import cn.shopex.ecshopx.goods.service.items.ItemsUrlKeyValidator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 销售分类 SEO 扩展字段（{@code seo_title}/{@code seo_description}/{@code seo_keywords}）与分类 URL Handle
 * （{@code url_key}）校验及三态写入解析。
 */
public final class CategorySeoAndUrlKeySupport {

	public static final int MAX_SEO_TITLE_LENGTH = 255;
	public static final int MAX_SEO_DESCRIPTION_LENGTH = 500;
	public static final int MAX_SEO_KEYWORDS_LENGTH = 255;
	public static final int MAX_URL_KEY_LENGTH = ItemsUrlKeyValidator.MAX_LENGTH;

	public static final Set<String> CATEGORY_RESERVED_WORDS =
			Set.of("categorylevel", "shopcategorylevel", "categoryinfo", "promoter", "saleable-filter");

	public enum SaveMode {
		UNCHANGED,
		CLEAR,
		SET
	}

	public record TextAction(SaveMode mode, String value) {
		public static final TextAction UNCHANGED = new TextAction(SaveMode.UNCHANGED, null);
		public static final TextAction CLEAR = new TextAction(SaveMode.CLEAR, null);
	}

	public record CategoryExtPatch(
			boolean isMainCategory,
			TextAction seoTitle,
			TextAction seoDescription,
			TextAction seoKeywords,
			TextAction urlKey) {
		public static final CategoryExtPatch IGNORED_MAIN_CATEGORY =
				new CategoryExtPatch(
						true,
						TextAction.UNCHANGED,
						TextAction.UNCHANGED,
						TextAction.UNCHANGED,
						TextAction.UNCHANGED);
	}

	private CategorySeoAndUrlKeySupport() {}

	public static CategoryExtPatch resolvePatch(Map<String, Object> params, boolean isMainCategory) {
		if (isMainCategory || params == null) {
			return CategoryExtPatch.IGNORED_MAIN_CATEGORY;
		}
		TextAction title = resolveTextField(params, "seo_title", "分类SEO标题", MAX_SEO_TITLE_LENGTH);
		TextAction desc = resolveTextField(params, "seo_description", "分类SEO描述", MAX_SEO_DESCRIPTION_LENGTH);
		TextAction keywords = resolveTextField(params, "seo_keywords", "分类SEO关键词", MAX_SEO_KEYWORDS_LENGTH);
		TextAction urlKey = resolveUrlKeyField(params);
		return new CategoryExtPatch(false, title, desc, keywords, urlKey);
	}

	private static TextAction resolveTextField(
			Map<String, Object> params, String key, String label, int maxLen) {
		if (!params.containsKey(key)) {
			return TextAction.UNCHANGED;
		}
		Object raw = params.get(key);
		if (raw == null) {
			return TextAction.CLEAR;
		}
		String trimmed = raw.toString().trim();
		if (trimmed.isEmpty()) {
			return TextAction.CLEAR;
		}
		if (trimmed.length() > maxLen) {
			throw new ResourceException(label + "长度不能超过" + maxLen + "个字符");
		}
		return new TextAction(SaveMode.SET, trimmed);
	}

	private static TextAction resolveUrlKeyField(Map<String, Object> params) {
		if (!params.containsKey("url_key")) {
			return TextAction.UNCHANGED;
		}
		Object raw = params.get("url_key");
		if (raw == null) {
			return TextAction.CLEAR;
		}
		String trimmed = raw.toString().trim();
		if (trimmed.isEmpty()) {
			return TextAction.CLEAR;
		}
		validateUrlKeyOrThrow(trimmed);
		return new TextAction(SaveMode.SET, trimmed);
	}

	public static void validateUrlKeyOrThrow(String slug) {
		if (slug == null || slug.isEmpty()) {
			return;
		}
		if (slug.length() > MAX_URL_KEY_LENGTH) {
			throw new ResourceException("分类URL别名长度不能超过" + MAX_URL_KEY_LENGTH + "个字符");
		}
		if (!ItemsUrlKeyValidator.SLUG_PATTERN.matcher(slug).matches()) {
			throw new ResourceException("分类URL别名仅允许小写字母、数字和单个连字符(-)，不能以连字符开头或结尾，且不能为纯数字");
		}
		if (isReserved(slug)) {
			throw new ResourceException("分类URL别名为系统保留词，请更换: " + slug);
		}
	}

	public static String normalizeSlugForLookupOrNull(String rawSlug) {
		if (rawSlug == null) {
			return null;
		}
		String normalized = rawSlug.trim().toLowerCase(Locale.ROOT);
		if (normalized.isEmpty() || normalized.length() > MAX_URL_KEY_LENGTH) {
			return null;
		}
		if (isReserved(normalized)) {
			return null;
		}
		if (!ItemsUrlKeyValidator.SLUG_PATTERN.matcher(normalized).matches()) {
			return null;
		}
		return normalized;
	}

	public static boolean isReserved(String slug) {
		return slug != null
				&& (ItemsUrlKeyReservedWords.isReserved(slug) || CATEGORY_RESERVED_WORDS.contains(slug));
	}
}
