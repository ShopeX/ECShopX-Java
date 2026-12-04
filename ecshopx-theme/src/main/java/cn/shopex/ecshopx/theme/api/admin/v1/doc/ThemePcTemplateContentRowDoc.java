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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；PC 模板内容行（ThemePcTemplateContentRowMapper 8 键 + 语言覆盖恒追加 name_lang/params_lang → **恒 10 键**）。
 * name/params 请求语言分表非空值覆盖；*_lang 恒单键 {规范化语言:生效文本}（无译文用基表值）。
 */
@Schema(name = "ThemePcTemplateContentRow")
public class ThemePcTemplateContentRowDoc {

	@Schema(description = "内容行ID", example = "3001")
	public Long theme_pc_template_content_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "模板ID（头尾行为 0）", example = "0")
	public Long theme_pc_template_id;

	@Schema(description = "名称（header/footer；语言覆盖）", example = "header")
	public String name;

	@Schema(description = "装修配置 JSON 文本（语言覆盖）",
			example = "{\"marker\":\"ECX_SP_WEB_DECORATION_DSL_V1\",\"components\":[]}")
	public String params;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "排序", example = "0")
	public Integer sort_by;

	@Schema(description = "名称语言映射（恒单键）", example = "{\"zh-CN\":\"header\"}")
	public java.util.Map<String, Object> name_lang;

	@Schema(description = "配置语言映射（恒单键）", example = "{\"zh-CN\":\"{}\"}")
	public java.util.Map<String, Object> params_lang;
}
