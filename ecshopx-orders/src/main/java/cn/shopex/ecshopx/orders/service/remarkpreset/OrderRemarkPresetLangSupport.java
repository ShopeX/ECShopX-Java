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

package cn.shopex.ecshopx.orders.service.remarkpreset;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.marketing.support.OutsideMultiLangTableSupport;
import cn.shopex.ecshopx.companys.service.CommonLangModWriteService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class OrderRemarkPresetLangSupport {

	public static final String TABLE_NAME = "orders_remark_presets";
	public static final String MODULE_NAME = "orders_remark_presets";
	public static final String FIELD_CONTENT = "content";
	private static final String OUTSIDE_LANG_TABLE_PREFIX = "outside_item_multi_lang_mod_lang_";

	private final CommonLangModWriteService commonLangModWriteService;
	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
	private final LangueProperties langueProperties;

	public OrderRemarkPresetLangSupport(
			CommonLangModWriteService commonLangModWriteService,
			NamedParameterJdbcTemplate namedParameterJdbcTemplate,
			LangueProperties langueProperties) {
		this.commonLangModWriteService = commonLangModWriteService;
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
		this.langueProperties = langueProperties;
	}

	public String resolveLang(String rawLang) {
		return langueProperties.resolveToSupportedTag(rawLang);
	}

	public boolean isDefaultLang(String resolvedLang) {
		return langueProperties.isDefaultLang(resolvedLang);
	}

	public void saveContent(long companyId, long dataId, String content, String resolvedLang) {
		commonLangModWriteService.saveLang(
				companyId, Map.of(FIELD_CONTENT, content), TABLE_NAME, dataId, MODULE_NAME, resolvedLang);
	}

	public void updateContent(long companyId, long dataId, String content, String resolvedLang) {
		commonLangModWriteService.updateLangData(
				companyId, Map.of(FIELD_CONTENT, content), TABLE_NAME, dataId, MODULE_NAME, resolvedLang);
	}

	public void deleteAllLangs(long companyId, long dataId) {
		List<String> langs = langueProperties.getList();
		if (langs == null || langs.isEmpty()) {
			return;
		}
		int cid = Math.toIntExact(companyId);
		for (String lang : langs) {
			if (!StringUtils.hasText(lang)) {
				continue;
			}
			commonLangModWriteService.deleteLang(cid, TABLE_NAME, dataId, MODULE_NAME, lang);
		}
	}

	public Map<Long, String> loadContentOverrides(
			long companyId, List<Long> dataIds, String resolvedLang) {
		if (dataIds == null || dataIds.isEmpty()) {
			return Map.of();
		}
		String table =
				OUTSIDE_LANG_TABLE_PREFIX
						+ OutsideMultiLangTableSupport.normalizeLangTableSuffix(resolvedLang);
		String sql =
				"SELECT data_id, attribute_value FROM "
						+ table
						+ " WHERE company_id = :company_id AND table_name = :table_name "
						+ "AND module_name = :module_name AND `field` = :field "
						+ "AND data_id IN (:data_ids) ORDER BY id ASC";
		MapSqlParameterSource params = new MapSqlParameterSource();
		params.addValue("company_id", companyId);
		params.addValue("table_name", TABLE_NAME);
		params.addValue("module_name", MODULE_NAME);
		params.addValue("field", FIELD_CONTENT);
		params.addValue("data_ids", dataIds);
		try {
			Map<Long, String> result =
					namedParameterJdbcTemplate.query(
							sql,
							params,
							rs -> {
								Map<Long, String> map = new LinkedHashMap<>();
								while (rs.next()) {
									long dataId = rs.getLong("data_id");
									String val = rs.getString("attribute_value");
									if (StringUtils.hasText(val)) {
										map.put(dataId, val);
									}
								}
								return map;
							});
			return result == null ? Map.of() : result;
		} catch (DataAccessException ignored) {
			return Map.of();
		}
	}
}