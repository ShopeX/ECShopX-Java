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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.service.CommonLangModWriteService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class OrderRemarkPresetLangSupportTest {

	@Mock
	private CommonLangModWriteService commonLangModWriteService;

	@Mock
	private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	private LangueProperties langueProperties;
	private OrderRemarkPresetLangSupport support;

	@BeforeEach
	void setUp() {
		langueProperties = new LangueProperties();
		langueProperties.setDefaultLang("zh-CN");
		langueProperties.setList(List.of("zh-CN", "en-CN", "ko-KR"));
		support =
				new OrderRemarkPresetLangSupport(
						commonLangModWriteService, namedParameterJdbcTemplate, langueProperties);
	}

	@Test
	void resolveLangFallsBackToDefaultAndIdentifiesNonDefault() {
		assertThat(support.resolveLang(null)).isEqualTo("zh-CN");
		assertThat(support.resolveLang("ko-KR")).isEqualTo("ko-KR");
		assertThat(support.isDefaultLang("zh-CN")).isTrue();
		assertThat(support.isDefaultLang("ko-KR")).isFalse();
	}

	@Test
	void saveAndUpdateDelegateToCommonLangModWriteService() {
		support.saveContent(10L, 100L, "문 앞에 놓아주세요", "ko-KR");
		verify(commonLangModWriteService)
				.saveLang(
						10L,
						Map.of("content", "문 앞에 놓아주세요"),
						"orders_remark_presets",
						100L,
						"orders_remark_presets",
						"ko-KR");

		support.updateContent(10L, 100L, "배송 전 연락", "ko-KR");
		verify(commonLangModWriteService)
				.updateLangData(
						10L,
						Map.of("content", "배송 전 연락"),
						"orders_remark_presets",
						100L,
						"orders_remark_presets",
						"ko-KR");
	}

	@Test
	void deleteAllLangsRemovesEveryConfiguredLocale() {
		support.deleteAllLangs(10L, 100L);
		verify(commonLangModWriteService)
				.deleteLang(10, "orders_remark_presets", 100L, "orders_remark_presets", "zh-CN");
		verify(commonLangModWriteService)
				.deleteLang(10, "orders_remark_presets", 100L, "orders_remark_presets", "en-CN");
		verify(commonLangModWriteService)
				.deleteLang(10, "orders_remark_presets", 100L, "orders_remark_presets", "ko-KR");
	}

	@Test
	@SuppressWarnings("unchecked")
	void loadContentOverridesQueriesMatchingOutsideLangShard() {
		when(namedParameterJdbcTemplate.query(
						contains("outside_item_multi_lang_mod_lang_koKR"),
						any(MapSqlParameterSource.class),
						any(ResultSetExtractor.class)))
				.thenReturn(Map.of(100L, "문 앞에 놓아주세요"));

		Map<Long, String> overrides = support.loadContentOverrides(10L, List.of(100L, 101L), "ko-KR");
		assertThat(overrides).containsEntry(100L, "문 앞에 놓아주세요").doesNotContainKey(101L);
	}
}