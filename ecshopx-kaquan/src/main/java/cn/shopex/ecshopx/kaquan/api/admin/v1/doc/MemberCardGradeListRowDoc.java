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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取会员等级列表行（MemberCardController.getGradeList）。
 * 证据：{@code MemberCardGradeQueryService.getGradeListByCompanyId}——buildBaseGradeRow 13 键
 * + member_count（会员计数）/default_grade（布尔化）/crm_open（恒 "false"）/voucher_package（券包绑定摘要）；
 * promotion_condition/privileges 经 parseJsonColumnForGradeList 覆盖（null/空白/非法 → null，否则解析值）；
 * grade_name/description/background_pic_url/grade_background 经 zh-CN 多语言分表覆盖；
 * 按 promotion_condition.total_consumption 升序排序。
 */
@Schema(name = "MemberCardGradeListRow", description = "会员等级行（基础 13 键 + 列表展示层 4 键）")
public class MemberCardGradeListRowDoc {

	@Schema(description = "公司 ID（库内字符串形态）", example = "38")
	public String company_id;

	@Schema(description = "等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "等级名称；存在 zh-CN 多语言分表值时被覆盖", example = "普通会员")
	public String grade_name;

	@Schema(description = "等级背景图；多语言覆盖", nullable = true)
	public String background_pic_url;

	@Schema(description = "等级背景；多语言覆盖", nullable = true)
	public String grade_background;

	@Schema(description = "升级条件（库 JSON 列解析；null/空白/非法 → null；常见键 total_consumption）", nullable = true)
	public Object promotion_condition;

	@Schema(description = "等级权益（库 JSON 列解析；null/空白/非法 → null；含归一 discount/discount_desc）", nullable = true)
	public Object privileges;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "第三方数据（库原样字符串）", nullable = true)
	public String third_data;

	@Schema(description = "外部 ID", example = "")
	public String external_id;

	@Schema(description = "等级描述；多语言覆盖", nullable = true)
	public String description;

	@Schema(description = "达摩 CRM 等级编码", example = "")
	public String dm_grade_code;

	@Schema(description = "该等级会员数（members 按 grade_id 计数）", example = "10")
	public Integer member_count;

	@Schema(description = "是否默认等级（布尔化）", example = "true")
	public Boolean default_grade;

	@Schema(description = "CRM 开启标记（本端点恒 \"false\"）", example = "false")
	public String crm_open;

	@Schema(description = "绑定券包摘要列表（grade 触发且 row_status=1；无绑定空数组）")
	public List<VoucherPackageDoc> voucher_package;

	@Schema(name = "MemberCardGradeListVoucherPackage", description = "券包摘要（CardPackageBindListQueryService.toSummaryMap）")
	public static class VoucherPackageDoc {

		@Schema(description = "券包 ID", example = "1")
		public Long package_id;

		@Schema(description = "券包标题", example = "新人券包")
		public String title;

		@Schema(description = "券包描述", example = "注册即送")
		public String package_describe;

		@Schema(description = "限领数量", nullable = true)
		public Integer limit_count;

		@Schema(description = "已领取数量", example = "0")
		public Integer get_num;
	}
}