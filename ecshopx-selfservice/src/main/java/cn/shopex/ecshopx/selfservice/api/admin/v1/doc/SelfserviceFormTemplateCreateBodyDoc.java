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
 * 仅 OpenAPI 文档；新增表单模板请求体（类型化 @FlexibleBody FormTemplateCreateRequest DTO；JSON 下空白标量由同名 query 回填）。
 * company_id 以 Operator JWT 覆盖（缺失/非数字 → 422「company_id 无效」）。id 键接受但创建忽略。
 */
@Schema(name = "SelfserviceFormTemplateCreateBody")
public class SelfserviceFormTemplateCreateBodyDoc {

	@Schema(description = "模板名（**必填非空**（trim）；否则 422「tem_name必填」；写多语言表）",
			example = "报名模板", requiredMode = Schema.RequiredMode.REQUIRED)
	public String tem_name;

	@Schema(description = "模板类型（**必填非空**（trim）；否则 422「tem_type必填」；不校验枚举）",
			example = "registration", requiredMode = Schema.RequiredMode.REQUIRED)
	public String tem_type;

	@Schema(description = "模板内容（**必填 JSON**（数组/对象/标量；字符串形式须为合法 JSON 否则 422「content JSON 无效」）；"
			+ "null → 422「content必填」；序列化落库+多语言）",
			example = "[]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object content;

	@Schema(description = "关键索引（可选 JSON；字符串形式须合法 JSON 否则 422「key_index JSON 无效」；**空数组/空对象不落库（null）**）",
			example = "[]")
	public Object key_index;

	@Schema(description = "状态（可选整数字符串；非数字 → 422「status 无效」；**0 → 忽略用缺省 1**；其他值原样）", example = "1")
	public String status;

	@Schema(description = "表单样式（可选；非空白才落库）", example = "")
	public String form_style;

	@Schema(description = "头部链接标题（可选；非 null 落库+多语言）", example = "")
	public String header_link_title;

	@Schema(description = "头部标题（可选；非 null 落库+多语言）", example = "")
	public String header_title;

	@Schema(description = "底部标题（可选；非 null 落库）", example = "")
	public String bottom_title;

	@Schema(description = "头图 URL（可选；非 null 落库+多语言）", example = "")
	public String header_bg_pic;

	@Schema(description = "头部高度（可选字符串；非 null 落库）", example = "")
	public String header_height;

	@Schema(description = "ID（接受但**创建忽略**）", example = "")
	public String id;
}
