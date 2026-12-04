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
 * 仅 OpenAPI 文档；更新表单元素配置项请求体（类型化 @FlexibleBody FormSettingCreateRequest DTO（未知键忽略）；
 * JSON 请求下空白标量由同名 query 回填）。company_id 以 Operator JWT 覆盖。
 * **本地化文案复用 tag 键**：id 缺失/非数字/≤0 → 「tagId不能为空」；field_title/field_name/form_element 缺失 → 「标签名称不能为空」。
 */
@Schema(name = "SelfserviceFormSettingUpdateBody")
public class SelfserviceFormSettingUpdateBodyDoc {

	@Schema(description = "配置 ID（**必填正整数**；缺失/空白/非数字/≤0 → 422「tagId不能为空」；id+company 查无/UPDATE 0 行 → 422「未查询到更新数据」）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public String id;

	@Schema(description = "字段标题（**必填非空**（trim）；否则 422「标签名称不能为空」；更新多语言 field_title）",
			example = "就餐人数", requiredMode = Schema.RequiredMode.REQUIRED)
	public String field_title;

	@Schema(description = "字段名（**必填非空**（trim）；否则 422「标签名称不能为空」；**重名 count 结果未使用（不拦截）**）",
			example = "diners", requiredMode = Schema.RequiredMode.REQUIRED)
	public String field_name;

	@Schema(description = "表单元素类型（**必填非空**（trim）；否则 422「标签名称不能为空」；radio/checkbox/select 时 options 剔空白 value；"
			+ "**options 剔空/非选择类 → 保留库内旧 options 不清空**（与创建不同））",
			example = "select", requiredMode = Schema.RequiredMode.REQUIRED)
	public String form_element;

	@Schema(description = "选项数组（可选；选择类且剔后非空才覆盖；空/缺省保留旧值）", example = "[{\"value\":\"1-2人\"}]")
	public java.util.List<SelfserviceFormSettingOptionItemDoc> options;

	@Schema(description = "图片 URL（可选；非空白才更新）", example = "")
	public String image_url;

	@Schema(description = "图片字段名（可选；非空白才更新）", example = "")
	public String pic_name;
}
