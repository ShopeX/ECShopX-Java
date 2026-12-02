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
 * 仅 OpenAPI 文档；更新会员标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagsController.updateTags}（:352-364）merged=query+body（body 覆盖）+
 * {@code MemberTagsUpdateService.updateTags}（:47-127）。读取 6 键：
 * tag_id（必填；缺失/空白 → 422「tagId不能为空」，非数字 → 422「tagId格式错误」）、
 * tag_name（必填；缺失/空白 → 422「标签名称不能为空」）、tag_color（必填；缺失/空白 → 422「标签颜色」）、
 * font_color（必填；缺失/空白 → 422「标签字体颜色」）、description（可选；containsKey 才更新，空白→null）、
 * category_id（可选；containsKey 才更新，宽松 int 缺省 0）。
 * 行查无/分销商不匹配/回读缺失 → 422「未查询到更新数据」；系统标签 → 422「系统标签不可编辑」（校验实体 tag_kind，非入参）。
 * company_id/distributor_id 由 JWT 注入。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberTagUpdateBody",
		description = "更新会员标签请求体（tag_id/tag_name/tag_color/font_color 必填；description/category_id 可选）")
public class MemberTagUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签主键 ID（必填；解析为 long，缺失/空白 → 422「tagId不能为空」，非数字 → 422「tagId格式错误」）",
			example = "1")
	public String tag_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签名称（必填；trim 非空，否则 422「标签名称不能为空」）",
			example = "高价值")
	public String tag_name;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签颜色（必填；trim 非空，否则 422「标签颜色」）",
			example = "#ff1939")
	public String tag_color;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "字体颜色（必填；trim 非空，否则 422「标签字体颜色」）",
			example = "#ffffff")
	public String font_color;

	@Schema(description = "标签描述（可选；提交才更新，空白 → null）", example = "高价值会员")
	public String description;

	@Schema(description = "分类 ID（可选；提交才更新，宽松 int，null/空白/非数字 → 0）", example = "0")
	public Integer category_id;
}