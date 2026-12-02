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
 * 仅 OpenAPI 文档；会员标签列表行（list 元素，恒 19 键）。
 * 证据：{@code MemberTagsSnakeFormatter.toSnakeTagRow}（:28-60）逐键写入 +
 * {@code MemberTagsListService.getTagsList}（:173-179）以实时会员数覆盖 self_tag_count +
 * {@code MemberTagsListLangReadService.applyListLang}（FIELDS=tag_name/description）按请求语言覆盖 tag_name/description。
 * 类型来自 {@code MemberTags} 域；company_id/distributor_id/created/updated 在 ≤Integer.MAX_VALUE 时收窄为 int32，否则 int64。
 * tag_id 转字符串；type 由 tag_kind 归一（system→system，否则 manual）；code 即 tag_code；rule_version null→1。
 */
@Schema(name = "MemberTagListRow")
public class MemberTagListRowDoc {

	@Schema(description = "标签主键 ID（**字符串**；null → null）", example = "1")
	public String tag_id;

	@Schema(description = "公司 ID（≤Integer.MAX 时 int32，否则 int64）", example = "1")
	public Long company_id;

	@Schema(description = "标签名称（可被请求语言切片覆盖）", example = "高价值")
	public String tag_name;

	@Schema(description = "标签描述（nullable；可被请求语言切片覆盖）", example = "高价值会员")
	public String description;

	@Schema(description = "标签 icon（nullable）", example = "")
	public String tag_icon;

	@Schema(description = "自定义标签添加人员 ID", example = "0")
	public Integer saleman_id;

	@Schema(description = "标签类型：online 线上发布 / self 私有自定义", example = "self")
	public String tag_status;

	@Schema(description = "分类 ID", example = "0")
	public Integer category_id;

	@Schema(description = "标签下会员数量（实时统计覆盖）", example = "12")
	public Integer self_tag_count;

	@Schema(description = "标签颜色", example = "#ff1939")
	public String tag_color;

	@Schema(description = "字体颜色", example = "#ffffff")
	public String font_color;

	@Schema(description = "分销商 ID（≤Integer.MAX 时 int32，否则 int64）", example = "0")
	public Long distributor_id;

	@Schema(description = "创建时间（Unix 秒；≤Integer.MAX 时 int32，否则 int64）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；≤Integer.MAX 时 int32，否则 int64）", example = "1700000000")
	public Long updated;

	@Schema(description = "标签来源：self 商户自定义 / staff 系统固定员工 tag", example = "self")
	public String source;

	@Schema(description = "企业微信标签 ID（nullable）", example = "")
	public String wechat_tag_id;

	@Schema(description = "标签种类（由 tag_kind 归一）：manual / system", example = "manual")
	public String type;

	@Schema(description = "标签编码（即 tag_code，nullable；系统标签必填）", example = "")
	public String code;

	@Schema(description = "规则版本（null → 1）", example = "1")
	public Integer rule_version;
}