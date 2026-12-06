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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 会员卡等级行（front VipGradeController.getGradeList → member_card_list）。
 * 证据：{@code MemberCardGradeQueryService.getGradeListByCompanyId(companyId, false)}——buildBaseGradeRow 13 键
 * + default_grade（布尔化）/crm_open（恒字符串 "false"）/voucher_package（券包绑定摘要 5 键，grade 触发且 row_status=1）；
 * **isMemberCount=false → 无 member_count 键**（区别 admin 列表端）；
 * promotion_condition/privileges 经 parseJsonColumnForGradeList 覆盖（null/空白/非法 → null）；
 * grade_name/description/background_pic_url/grade_background 经 zh-CN 多语言分表覆盖；
 * 按 promotion_condition.total_consumption 升序排序。券包摘要行复用同源 admin {@link MembersFrontGradeVoucherPackageDoc}。
 */
/** 派生重建自同源 kaquan KaquanFrontMemberCardGradeRowDoc.java（members 无 kaquan Maven 依赖，kaquan 反向依赖 members）。键集/语义同源。 */
@Schema(name = "MembersFrontGradeInfoRow", description = "会员卡等级行（16 键；无 member_count）")
public class MembersFrontGradeInfoRowDoc {

	@Schema(description = "公司 ID（库内字符串形态）", example = "38")
	public String company_id;

	@Schema(description = "等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "等级名称（zh-CN 多语言分表值覆盖）", example = "普通会员")
	public String grade_name;

	@Schema(description = "会员卡背景图 URL（多语言覆盖）", nullable = true)
	public String background_pic_url;

	@Schema(description = "等级背景（多语言覆盖）", nullable = true)
	public String grade_background;

	@Schema(description = "升级条件（库 JSON 列解析；null/空白/非法 → null；已知键 total_consumption（排序键，数值）；其余存储键透传）",
			example = "{\"total_consumption\":0}", nullable = true)
	public Object promotion_condition;

	@Schema(description = "等级权益（库 JSON 列解析；null/空白/非法 → null；写入端归一键 discount（0 或 100-折数*10）/discount_desc（折数字符串，缺省 \"10\"）；其余存储键透传）",
			example = "{\"discount\":0,\"discount_desc\":\"10\"}", nullable = true)
	public Object privileges;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "第三方数据（库值透传）", nullable = true)
	public String third_data;

	@Schema(description = "外部 ID（库值透传）", nullable = true)
	public String external_id;

	@Schema(description = "等级说明（zh-CN 多语言分表值覆盖）", nullable = true)
	public String description;

	@Schema(description = "大润发等级编码（库值透传）", nullable = true)
	public String dm_grade_code;

	@Schema(description = "是否默认等级（布尔化）", example = "true")
	public Boolean default_grade;

	@Schema(description = "CRM 开关（**恒字符串 \"false\"**）", example = "false")
	public String crm_open;

	@ArraySchema(arraySchema = @Schema(description = "绑定券包摘要列表（无绑定 → []）"),
			schema = @Schema(implementation = MembersFrontGradeVoucherPackageDoc.class))
	public List<MembersFrontGradeVoucherPackageDoc> voucher_package;
}