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
 * 仅 OpenAPI 文档；获取付费会员等级卡列表行（VipGradeController.listDataVipGrade）。
 * 证据：{@code VipGradeListQueryService.toRowMap} 15 键 + voucher_package（vip_grade 触发且 row_status=1 的券包摘要）；
 * price_list/privileges 为库 JSON 列解析（null/空白/非法 → null）；external_id null → 空串。
 * 分页固定第 1 页、每页 100 条、created 升序。
 */
@Schema(name = "VipGradeListRow", description = "付费会员等级卡行（基础 15 键 + voucher_package）")
public class VipGradeListRowDoc {

	@Schema(description = "付费会员等级 ID", example = "1")
	public Long vip_grade_id;

	@Schema(description = "公司 ID（库内整型）", example = "38")
	public Integer company_id;

	@Schema(description = "等级名称", example = "月度会员")
	public String grade_name;

	@Schema(description = "等级类型（实体默认 vip）", example = "vip")
	public String lv_type;

	@Schema(description = "是否默认等级（布尔）", example = "false")
	public Boolean default_grade;

	@Schema(description = "是否禁用（is_disabled=false 请求时仅返回未禁用行）", example = "false")
	public Boolean is_disabled;

	@Schema(description = "等级背景图（可为 null）", nullable = true)
	public String background_pic_url;

	@Schema(description = "等级描述（可为 null）", nullable = true)
	public String description;

	@Schema(description = "价格列表（库 JSON 列解析；null/空白/非法 → null）", nullable = true)
	public Object price_list;

	@Schema(description = "等级权益（库 JSON 列解析；null/空白/非法 → null）", nullable = true)
	public Object privileges;

	@Schema(description = "创建时间（epoch 秒；列表按此升序）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "导购标题（可为 null）", nullable = true)
	public String guide_title;

	@Schema(description = "是否默认（布尔，实体默认 false）", example = "false")
	public Boolean is_default;

	@Schema(description = "外部 ID（null → 空串）", example = "")
	public String external_id;

	@Schema(description = "绑定券包摘要列表（vip_grade 触发且 row_status=1；无绑定空数组）")
	public List<VoucherPackageDoc> voucher_package;

	@Schema(name = "VipGradeListVoucherPackage", description = "券包摘要（CardPackageBindListQueryService.toSummaryMap）")
	public static class VoucherPackageDoc {

		@Schema(description = "券包 ID", example = "1")
		public Long package_id;

		@Schema(description = "券包标题", example = "会员券包")
		public String title;

		@Schema(description = "券包描述", example = "开通即送")
		public String package_describe;

		@Schema(description = "限领数量", nullable = true)
		public Integer limit_count;

		@Schema(description = "已领取数量", example = "0")
		public Integer get_num;
	}
}