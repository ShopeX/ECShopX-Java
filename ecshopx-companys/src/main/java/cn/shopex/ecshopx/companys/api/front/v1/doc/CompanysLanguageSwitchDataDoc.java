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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；已启用语言列表 data（defaultLanguage/enabledLanguages 恒有；updatedAt 条件键〔设置存在时〕）。
 */
@Schema(name = "CompanysLanguageSwitchData")
public class CompanysLanguageSwitchDataDoc {

	@Schema(description = "默认语言码", example = "zh-CN")
	public String defaultLanguage;

	@Schema(description = "已启用语言数组（见 CompanysLanguageSwitchRow；无 → []）")
	public java.util.List<CompanysLanguageSwitchRowDoc> enabledLanguages;

	@Schema(description = "更新时间（**条件键：设置有 updatedAt**）", nullable = true)
	public Object updatedAt;
}
