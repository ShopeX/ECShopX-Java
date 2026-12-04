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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新表单模板请求体（类型化 @FlexibleBody FormTemplateCreateRequest DTO；JSON 下空白标量 query 回填）。
 * company_id 以 Operator JWT 覆盖。本地化文案：id → 「id 不能为空」；tem_name → 「标题不能为空」；content → 「内容不能为空」。
 */
@Schema(name = "SelfserviceFormTemplateUpdateBody")
public class SelfserviceFormTemplateUpdateBodyDoc {

	@Schema(description = "模板 ID（**必填正整数**；缺失/空白/非数字/≤0 → 422「id 不能为空」；id+company 查无/UPDATE 0 行 → 422「未查询到更新数据」）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public String id;

	@Schema(description = "模板名（**必填非空**（trim）；否则 422「标题不能为空」；更新多语言）",
			example = "报名模板（改）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String tem_name;

	@Schema(description = "模板内容（**必填 JSON**；null → 422「内容不能为空」；字符串形式非法 JSON → 422「content JSON 无效」；"
			+ "**空数组/空对象不覆盖库内旧值**（多语言仍写入传值））",
			example = "[{\"field_name\":\"name\"}]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object content;

	@Schema(description = "关键索引（可选 JSON；字符串非法 → 422「key_index JSON 无效」；空数组/空对象不覆盖）", example = "[]")
	public Object key_index;

	@Schema(description = "状态（可选整数字符串；非数字 → 422「status 无效」；0 → 忽略不更新）", example = "1")
	public String status;

	@Schema(description = "模板类型（可选；非空白才更新）", example = "registration")
	public String tem_type;

	@Schema(description = "表单样式（可选；非空白才更新）", example = "")
	public String form_style;

	@Schema(description = "头部链接标题（可选；非 null 更新+多语言）", example = "")
	public String header_link_title;

	@Schema(description = "头部标题（可选；非 null 更新+多语言）", example = "")
	public String header_title;

	@Schema(description = "底部标题（可选；非 null 更新）", example = "")
	public String bottom_title;

	@Schema(description = "头图 URL（可选；非 null 更新+多语言）", example = "")
	public String header_bg_pic;

	@Schema(description = "头部高度（可选；非 null 更新）", example = "")
	public String header_height;
}
