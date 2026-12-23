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

import cn.shopex.ecshopx.common.marketing.support.OutsideMultiLangTableSupport;
import cn.shopex.ecshopx.goods.support.ItemLangShardJdbc;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ItemsCategoryMultiLangApplier {

	private static final String TABLE = "items_category";

	private static final List<String> MULTI_LANG_FIELDS =
			List.of("category_name", "seo_title", "seo_description", "seo_keywords");

	private final ItemLangShardJdbc itemLangShardJdbc;

	public ItemsCategoryMultiLangApplier(ItemLangShardJdbc itemLangShardJdbc) {
		this.itemLangShardJdbc = itemLangShardJdbc;
	}

	/**
	 * 在组树之前对平面行按语言覆盖 {@code category_name} 及 SEO 字段（{@code seo_title}/{@code seo_description}/{@code seo_keywords}）。
	 */
	public void apply(long companyId, String countryCode, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		Set<Long> ids = new HashSet<>();
		for (Map<String, Object> row : rows) {
			Long id = ItemsCategoryTreeService.toLongKey(row.get("category_id"));
			if (id != null && id != 0L) {
				ids.add(id);
			}
		}
		if (ids.isEmpty()) {
			return;
		}
		String lang = StringUtils.hasText(countryCode) ? countryCode.trim() : "zh-CN";
		String langAlt = OutsideMultiLangTableSupport.normalizeLangTableSuffix(lang);
		Map<Long, Map<String, String>> exact = new HashMap<>();
		Map<Long, Map<String, String>> other = new HashMap<>();
		for (Map<String, Object> m : itemLangShardJdbc.listFieldRows(
				companyId, lang, TABLE, TABLE, ids, MULTI_LANG_FIELDS)) {
			String field = resolveFieldKey(m.get("field"));
			String val = toText(m.get("attribute_value"));
			Long dataId = toLong(m.get("data_id"));
			if (dataId == null || !StringUtils.hasText(val)) {
				continue;
			}
			exact.computeIfAbsent(dataId, k -> new HashMap<>()).put(field, val);
		}
		if (!langAlt.equals(OutsideMultiLangTableSupport.normalizeLangTableSuffix(lang))) {
			for (Map<String, Object> m : itemLangShardJdbc.listFieldRows(
					companyId, langAlt, TABLE, TABLE, ids, MULTI_LANG_FIELDS)) {
				String field = resolveFieldKey(m.get("field"));
				String val = toText(m.get("attribute_value"));
				Long dataId = toLong(m.get("data_id"));
				if (dataId == null || !StringUtils.hasText(val)) {
					continue;
				}
				other.computeIfAbsent(dataId, k -> new HashMap<>()).putIfAbsent(field, val);
			}
		}
		for (Map<String, Object> row : rows) {
			Long id = ItemsCategoryTreeService.toLongKey(row.get("category_id"));
			Map<String, String> exactMap = exact.get(id);
			Map<String, String> otherMap = other.get(id);
			for (String field : MULTI_LANG_FIELDS) {
				String tr = exactMap != null ? exactMap.get(field) : null;
				if (tr == null && otherMap != null) {
					tr = otherMap.get(field);
				}
				if (tr != null && !tr.isEmpty()) {
					row.put(field, tr);
				}
			}
		}
	}

	/**
	 * 写入或更新当前语言下的 {@code category_name} 多语言行。
	 */
	public void upsertCategoryNameLang(long companyId, long dataId, String categoryName, String langCode) {
		if (categoryName == null) {
			return;
		}
		upsertFieldLang(companyId, dataId, "category_name", categoryName, langCode);
	}

	/**
	 * 按三态语义写入或清空当前语言下的分类 SEO 字段（{@code seo_title}/{@code seo_description}/{@code seo_keywords}）。
	 */
	public void upsertSeoFieldsLang(
			long companyId,
			long dataId,
			CategorySeoAndUrlKeySupport.CategoryExtPatch patch,
			String langCode) {
		if (patch == null || patch.isMainCategory() || dataId <= 0L) {
			return;
		}
		applyOneFieldLang(companyId, dataId, "seo_title", patch.seoTitle(), langCode);
		applyOneFieldLang(companyId, dataId, "seo_description", patch.seoDescription(), langCode);
		applyOneFieldLang(companyId, dataId, "seo_keywords", patch.seoKeywords(), langCode);
	}

	public void upsertFieldLang(long companyId, long dataId, String field, String value, String langCode) {
		if (value == null || dataId <= 0L || !StringUtils.hasText(field)) {
			return;
		}
		String lang = StringUtils.hasText(langCode) ? langCode.trim() : "zh-CN";
		itemLangShardJdbc.upsert(companyId, dataId, lang, TABLE, TABLE, field, value);
	}

	public void deleteCategoryLangData(Collection<Long> categoryIds) {
		if (categoryIds == null || categoryIds.isEmpty()) {
			return;
		}
		itemLangShardJdbc.deleteByTableModuleDataIds(TABLE, TABLE, categoryIds);
	}

	private void applyOneFieldLang(
			long companyId,
			long dataId,
			String field,
			CategorySeoAndUrlKeySupport.TextAction action,
			String langCode) {
		if (action == null || action.mode() == CategorySeoAndUrlKeySupport.SaveMode.UNCHANGED) {
			return;
		}
		if (action.mode() == CategorySeoAndUrlKeySupport.SaveMode.CLEAR) {
			upsertFieldLang(companyId, dataId, field, "", langCode);
			return;
		}
		upsertFieldLang(companyId, dataId, field, action.value(), langCode);
	}

	private static String resolveFieldKey(Object rawField) {
		String f = toText(rawField);
		return StringUtils.hasText(f) ? f.trim() : "category_name";
	}

	private static Long toLong(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		return null;
	}

	private static String toText(Object v) {
		return v == null ? null : String.valueOf(v);
	}
}
