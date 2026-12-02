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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；新增标签组请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagsController.createTagGroup}（:1057-1095）merged=query+body（body 覆盖；tag_ids 逗号串预拆分为数组）+
 * {@code MemberTagsCreateService.createTagGroup}（:155-272）+ {@code RequestCountryCode.resolve}（读 country_code）。读取 5 键：
 * group_name（必填；空白 → 422「标签组名称不能为空」）、description（可选，null→空串）、
 * tag_ids（可选；绑定已有标签，数组/逗号串/数字 → 去重 long>0，仅本公司本分销商有效标签入库）、
 * tags（可选；新建标签数组，每项 tag_name 必填否则 422「标签名称不能为空」，项内系统标签守卫 → 422「系统标签不可编辑」）、
 * country_code（可选；多语言语种）。
 * 首个标签组时若公司已有标签，自动创建「默认标签组」并绑定全部标签。company_id/distributor_id 由 JWT 注入。双通道：query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberTagGroupCreateBody",
		description = "新增标签组请求体（group_name 必填；description/tag_ids/tags/country_code 可选）")
public class MemberTagGroupCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签组名称（必填；trim 非空，否则 422「标签组名称不能为空」）",
			example = "高价值人群组")
	public String group_name;

	@Schema(description = "描述（可选；null → 空串）", example = "")
	public String description;

	@Schema(description = "绑定已有标签 ID（可选；数组/逗号串/数字 → 去重 long>0，仅本公司本分销商有效标签绑定）", example = "[1,2]")
	public List<Long> tag_ids;

	@Schema(description = "新建标签数组（可选；每项随组创建并绑定，tag_name 必填）")
	public List<MemberTagGroupCreateTagItemDoc> tags;

	@Schema(description = "多语言语种（可选；写入对应语言切片表，缺省按请求 Locale）", example = "zh-CN")
	public String country_code;

	/** tags 元素（随组新建的标签 payload；tag_name 必填，其余可选；tag_kind/type/tag_code/code 仅系统标签校验）。 */
	@Schema(name = "MemberTagGroupCreateTagItem")
	public static class MemberTagGroupCreateTagItemDoc {

		@Schema(
				requiredMode = Schema.RequiredMode.REQUIRED,
				description = "标签名称（必填；空白 → 422「标签名称不能为空」；重复 → 422「标签名称不能重复」）",
				example = "高价值")
		public String tag_name;

		@Schema(description = "标签颜色（可选；缺省 #ff1939）", example = "#ff1939")
		public String tag_color;

		@Schema(description = "字体颜色（可选；缺省 #ffffff）", example = "#ffffff")
		public String font_color;

		@Schema(description = "标签描述（可选；空白 → null）", example = "")
		public String description;

		@Schema(description = "分类 ID（可选；宽松 int，缺省 0）", example = "0")
		public Integer category_id;

		@Schema(description = "标签种类（仅校验，不入库；system → 422「系统标签不可编辑」；新建固定 manual）", example = "manual")
		public String tag_kind;

		@Schema(description = "tag_kind 别名（仅校验；system → 422「系统标签不可编辑」）", example = "manual")
		public String type;

		@Schema(description = "标签编码（仅校验；保留编码 → 422「系统标签不可编辑」）", example = "")
		public String tag_code;

		@Schema(description = "tag_code 别名（仅校验；保留编码 → 422「系统标签不可编辑」）", example = "")
		public String code;
	}
}