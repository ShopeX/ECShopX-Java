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
 * 仅 OpenAPI 文档；新增表单元素配置项请求体（**类型化 @FlexibleBody FormSettingCreateRequest DTO**（未知键忽略）；
 * JSON 请求下 body 空白标量由同名 query 回填；非 JSON 时 options 由扁平参数解析）。
 * company_id 以 Operator JWT 覆盖（缺失/非数字 → 422「company_id 无效」）。id 键接受但创建忽略。
 */
@Schema(name = "SelfserviceFormSettingCreateBody")
public class SelfserviceFormSettingCreateBodyDoc {

	@Schema(description = "字段标题（**必填非空**（trim）；否则 422「field_title必填」；写多语言表）",
			example = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
	public String field_title;

	@Schema(description = "字段名（**必填非空**（trim）；否则 422「field_name必填」；**同名字段重复不校验（count 结果未使用）**）",
			example = "name", requiredMode = Schema.RequiredMode.REQUIRED)
	public String field_name;

	@Schema(description = "表单元素类型（**必填非空**（trim）；否则 422「form_element必填」；不校验枚举；"
			+ "**radio/checkbox/select 时 options 必填**（null → 422「options 不能为空」；value 空白元素剔除；剔空 → options=null）；其他类型 options 忽略）",
			example = "select", requiredMode = Schema.RequiredMode.REQUIRED)
	public String form_element;

	@Schema(description = "选项数组（选择类必填；元素 value/image_url；非选择类忽略）", example = "[{\"value\":\"选项A\"}]")
	public java.util.List<SelfserviceFormSettingOptionItemDoc> options;

	@Schema(description = "图片 URL（可选；空白 → 空串落库）", example = "")
	public String image_url;

	@Schema(description = "图片字段名（可选；空白 → null）", example = "")
	public String pic_name;

	@Schema(description = "ID（接受但**创建忽略**）", example = "")
	public String id;
}
