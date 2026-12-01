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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取语言设置成功信封，对应
 * {@code ApiResult.ok(LanguageSettingRedisService.getAdminSetting(companyId))}：
 * data 6 固定键 + 条件 updatedAt。languages 恒 6 行（FIXED_ORDER：zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU）。
 * Redis languageSetting:{companyId} 缺失/空白/读取或解析失败 → 默认（version=0、defaultLanguage=zh-CN、仅 zh-CN 启用、无 updatedAt），静默。
 */
@Schema(name = "CompanysLanguageSettingGetSuccessEnvelope")
public class CompanysLanguageSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "语言设置（6 固定键 + 条件 updatedAt，CompanysLanguageSettingGetData）")
	public CompanysLanguageSettingGetDataDoc data;

	@Schema(name = "CompanysLanguageSettingGetData")
	public static class CompanysLanguageSettingGetDataDoc {

		@Schema(description = "乐观锁版本（未保存过 0；每次保存 +1）", example = "0")
		public Integer version;

		@Schema(description = "默认语言 canonical code（zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU；非法存储值归一 zh-CN）",
				example = "zh-CN")
		public String defaultLanguage;

		@Schema(description = "已启用语言数（6 种中 enabled=true 计数）", example = "1")
		public Integer enabledCount;

		@Schema(description = "语言行数组（恒 6 行，FIXED_ORDER 顺序；行恒 4 键）")
		public List<CompanysLanguageSettingGetRowDoc> languages;

		@Schema(description = "配置是否有效（默认语言在该公司已启用）", example = "true")
		public Boolean configValid;

		@Schema(
				description = "配置警告（恒有键；configValid=true 时 null；false 时 i18n 文案，缺省「默认语言未启用，请保存修正配置」）",
				example = "默认语言未启用，请保存修正配置", nullable = true)
		public String configWarning;

		@Schema(description = "最近保存时间（Unix 毫秒；条件键：仅已保存且可解析时出现）", example = "1700000000000")
		public Long updatedAt;
	}

	@Schema(name = "CompanysLanguageSettingGetRow")
	public static class CompanysLanguageSettingGetRowDoc {

		@Schema(description = "语言 canonical code", example = "zh-CN",
				allowableValues = {"zh-CN", "en-CN", "ar-SA", "zh-TW", "ja-JP", "ru-RU", "ko-KR"})
		public String code;

		@Schema(description = "展示名（中文/English/العربية/中文繁体/日本語/Русский/한국어）", example = "中文")
		public String displayName;

		@Schema(description = "是否启用", example = "true")
		public Boolean enabled;

		@Schema(description = "排序（FIXED_ORDER 序号 1..7）", example = "1")
		public Integer sort;
	}
}