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
 * 仅 OpenAPI 文档；编辑 PC 模板请求体（**@FlexibleBody(required=false) JsonNode → convertValue PcTemplateEditRequest，6 键**）。
 * body null → 422「请求体不能为空」；theme_pc_template_id **字符串**（空白 → 422「缺少theme_pc_template_id」；非整数/≤0 → 422「模板页面不存在」）。
 * status 仅 0/1/2（其他 → 422「启用状态不合法」；0 不更新；index+1 同店铺互斥排除自身）。
 * template_title/template_description/page_type：**非空且非 "0" 才更新**（默认语种写主表；非默认语种标题/描述写语言分表）；
 * distributor_id 提供即更新（负数钳位 0）。**无主表字段更新且无译文更新时不写库直接回读**。
 * company_id 取 Operator JWT；请求语言取 RequestLangTag。
 */
@Schema(name = "ThemePcTemplateEditBody")
public class ThemePcTemplateEditBodyDoc {

	@Schema(description = "PC 模板ID（**必填字符串**；空白 → 422「缺少theme_pc_template_id」；非整数/≤0/不存在 → 422「模板页面不存在」）",
			example = "201", requiredMode = Schema.RequiredMode.REQUIRED)
	public String theme_pc_template_id;

	@Schema(description = "页面名称（非空且非 \"0\" 才更新；默认语种主表/非默认语种分表；trim）", example = "PC 首页模板（改）")
	public String template_title;

	@Schema(description = "页面描述（规则同 template_title）", example = "改版首页")
	public String template_description;

	@Schema(description = "页面类型（非空且非 \"0\" 才更新；**编辑不校验枚举**）", example = "custom")
	public String page_type;

	@Schema(description = "店铺ID（提供即更新；负数钳位 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "启用状态（仅 0/1/2；0 不更新；index+1 同店铺互斥排除自身）", example = "1",
			allowableValues = {"0", "1", "2"})
	public Integer status;
}
