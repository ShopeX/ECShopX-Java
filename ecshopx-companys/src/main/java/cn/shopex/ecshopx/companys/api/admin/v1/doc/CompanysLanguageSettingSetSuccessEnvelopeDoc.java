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
 * 仅 OpenAPI 文档；保存语言设置成功信封，对应
 * {@code ApiResult.ok(LanguageSettingRedisService.saveSetting(...))}：data 恒 6 键
 * （result/version/defaultLanguage/enabledCount/languages/message）。
 * 整键覆盖写 Redis languageSetting:{companyId}（version+1，updatedAt 毫秒）；
 * 序列化失败「companys 语言设置 JSON 序列化失败」/写入失败「companys 语言设置 Redis 写入失败」422。
 */
@Schema(name = "CompanysLanguageSettingSetSuccessEnvelope")
public class CompanysLanguageSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 6 键，CompanysLanguageSettingSetData）")
	public CompanysLanguageSettingSetDataDoc data;

	@Schema(name = "CompanysLanguageSettingSetData")
	public static class CompanysLanguageSettingSetDataDoc {

		@Schema(description = "保存成功标记（布尔 true）", example = "true")
		public Boolean result;

		@Schema(description = "新版本号（已保存过 +1，首次 1）", example = "2")
		public Integer version;

		@Schema(description = "默认语言 canonical code", example = "zh-CN")
		public String defaultLanguage;

		@Schema(description = "已启用语言数", example = "2")
		public Long enabledCount;

		@Schema(description = "语言行数组（恒 6 行，行恒 4 键，与 GET 行同构）")
		public List<CompanysLanguageSettingGetSuccessEnvelopeDoc.CompanysLanguageSettingGetRowDoc> languages;

		@Schema(description = "保存提示（i18n，缺省「语言设置已保存」）", example = "语言设置已保存")
		public String message;
	}
}