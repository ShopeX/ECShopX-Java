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

/**
 * 仅 OpenAPI 文档；新增会员标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagsController.createTags}（:110-132）merged=query+body（body 覆盖）+
 * {@code MemberTagsCreateService.createTags}（:80-153）+ {@code MemberSystemTagWriteGuard.rejectCreatePayload}（:51-62）
 * + {@code RequestCountryCode.resolve}（读 country_code）。
 * 入库字段：tag_name（必填，trim 非空否则 422「标签名称不能为空」；重复 → 422「标签名称不能重复」）、
 * tag_color（缺省 #ff1939）、font_color（缺省 #ffffff）、description（空白→null）、category_id（宽松 int，缺省 0）、
 * group_id（>0 绑定标签组，组不存在/非数字 → 422「标签组不存在或不属于当前公司」）、country_code（多语言写入语种）。
 * 仅校验不入库：tag_kind/type（值 system → 422「系统标签不可编辑」）、tag_code/code（保留编码 new_customer/birthday_this_month/sleeping_user → 同文案）。
 * 新建标签固定 tag_kind=manual。company_id/distributor_id 由 JWT 注入。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberTagCreateBody",
		description = "新增会员标签请求体（tag_name 必填；其余可选；tag_kind/type/tag_code/code 仅做系统标签校验）")
public class MemberTagCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签名称（必填；trim 非空，否则 422「标签名称不能为空」；同公司同分销商重复 → 422「标签名称不能重复」）",
			example = "高价值")
	public String tag_name;

	@Schema(description = "标签颜色（可选；缺省 #ff1939）", example = "#ff1939")
	public String tag_color;

	@Schema(description = "字体颜色（可选；缺省 #ffffff）", example = "#ffffff")
	public String font_color;

	@Schema(description = "标签描述（可选；空白 → null）", example = "高价值会员")
	public String description;

	@Schema(description = "分类 ID（可选；宽松 int，null/空白/非数字 → 0）", example = "0")
	public Integer category_id;

	@Schema(description = "标签组 ID（可选；>0 绑定标签组，组不存在或非数字 → 422「标签组不存在或不属于当前公司」；0/空白 → 不绑定）", example = "1")
	public Long group_id;

	@Schema(description = "多语言语种（可选；写入对应语言切片表，缺省按请求 Locale）", example = "zh-CN")
	public String country_code;

	@Schema(description = "标签种类（仅校验，不入库；值 system → 422「系统标签不可编辑」；新建固定 manual）", example = "manual")
	public String tag_kind;

	@Schema(description = "tag_kind 别名（仅校验，不入库；值 system → 422「系统标签不可编辑」）", example = "manual")
	public String type;

	@Schema(description = "标签编码（仅校验，不入库；保留编码 new_customer/birthday_this_month/sleeping_user → 422「系统标签不可编辑」）", example = "")
	public String tag_code;

	@Schema(description = "tag_code 别名（仅校验，不入库；保留编码 → 422「系统标签不可编辑」）", example = "")
	public String code;
}