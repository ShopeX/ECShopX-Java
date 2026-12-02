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
 * 仅 OpenAPI 文档；编辑标签组请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberTagsController.updateTagGroup}（:1496-1535）merged=query+body（body 覆盖；deleteids 逗号串预拆分为数组）+
 * {@code MemberTagsCreateService.updateTagGroup}（:274-441）+ {@code RequestCountryCode.resolve}（读 country_code）。读取 5 键：
 * group_name（必填；空白 → 422「标签组名称不能为空」）、description（可选；键存在才生效，null→null 否则 toString 原样）、
 * deleteids（可选；数组/逗号串/数字 → 去重 long>0；删会员关联并递减 self_tag_count、删组关联、孤儿标签删除）、
 * tags（可选；upsert 数组，每项 tag_name 必填；tag_id 缺省/0 → 新建，>0 → 更新既有标签）、
 * country_code（可选；仅 tags 新建标签时写多语言切片）。
 * company_id/distributor_id 由 JWT 注入。双通道：query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberTagGroupUpdateBody",
		description = "编辑标签组请求体（group_name 必填；description/deleteids/tags/country_code 可选）")
public class MemberTagGroupUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签组名称（必填；trim 非空，否则 422「标签组名称不能为空」）",
			example = "高价值人群组")
	public String group_name;

	@Schema(description = "描述（可选；键存在才生效：null → null，否则 toString 原样入库，不 trim）", example = "重点运营人群")
	public String description;

	@Schema(
			description = "待移除标签 ID（可选；数组/逗号串/数字 → 去重 long>0，非法元素忽略；"
					+ "逐个删除本公司会员-标签关联并递减 members_tags.self_tag_count（GREATEST 0）、删除本组关联；"
					+ "标签不再被其他组引用时删除标签本身）",
			example = "[3,4]")
	public List<Long> deleteids;

	@Schema(description = "标签 upsert 数组（可选；每项须为对象且 tag_name 必填；tag_id 缺省/0 → 随组新建，>0 → 更新既有标签并幂等绑定本组）")
	public List<MemberTagGroupUpdateTagItemDoc> tags;

	@Schema(description = "多语言语种（可选；仅 tags 新建标签时写入对应语言切片表，缺省按请求 Locale）", example = "zh-CN")
	public String country_code;

	/**
	 * tags 元素（upsert payload）。证据：MemberTagsCreateService.updateTagGroup（:382-435）分流 +
	 * createTagWithGroupInSameTx（:600-647，新建）+ MemberSystemTagWriteGuard.rejectCreatePayload（:51-62，仅新建分支）。
	 * tag_kind/type/tag_code/code 仅新建分支做系统标签校验，更新分支不读取。
	 */
	@Schema(name = "MemberTagGroupUpdateTagItem")
	public static class MemberTagGroupUpdateTagItemDoc {

		@Schema(
				requiredMode = Schema.RequiredMode.REQUIRED,
				description = "标签名称（必填；空白 → 422「标签名称不能为空」；同公司同分销商重复 → 422「标签名称不能重复」，更新时排除自身）",
				example = "高价值")
		public String tag_name;

		@Schema(
				description = "标签 ID（可选；缺省/0/空串 → 新建；>0 → 更新既有标签，须属本公司本分销商否则 422「标签不存在或不属于当前公司」；"
						+ "负数/非数字 → 422 同文案；接受数字或数字字符串）",
				example = "12")
		public Long tag_id;

		@Schema(description = "标签颜色（新建缺省 #ff1939；更新时键存在才生效，空白 → 保留原值）", example = "#ff1939")
		public String tag_color;

		@Schema(description = "字体颜色（新建缺省 #ffffff；更新时键存在才生效，空白 → 保留原值）", example = "#ffffff")
		public String font_color;

		@Schema(description = "标签描述（可选；空白 → null）", example = "")
		public String description;

		@Schema(description = "分类 ID（可选；宽松 int：非数字/空白 → 0；更新时键存在才生效）", example = "0")
		public Integer category_id;

		@Schema(description = "标签种类（仅新建分支校验，不入库；system → 422「系统标签不可编辑」；新建固定 manual；更新分支不读取）", example = "manual")
		public String tag_kind;

		@Schema(description = "tag_kind 别名（仅新建分支校验；system → 422「系统标签不可编辑」；更新分支不读取）", example = "manual")
		public String type;

		@Schema(
				description = "标签编码（仅新建分支校验；保留编码 new_customer/birthday_this_month/sleeping_user → 422「系统标签不可编辑」；更新分支不读取）",
				example = "")
		public String tag_code;

		@Schema(description = "tag_code 别名（tag_code 为 null 时读取；仅新建分支校验；保留编码 → 422「系统标签不可编辑」）", example = "")
		public String code;
	}
}