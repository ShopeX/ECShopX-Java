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

/**
 * 仅 OpenAPI 文档；获取指定用户付费会员等级到期时间列表行（VipGradeController.getAllUserVipGrade）。
 * 证据：{@code VipGradeUserUseListService.toRowMap} 15 键 + end_time/is_had_vip（按 lv_type 匹配有效关系：
 * user_id 匹配或 IS NULL、CAST(end_date AS UNSIGNED)>now、id DESC、第 1 页 100 条）；
 * end_time 为关系 end_date 的 yyyy-MM-dd（Asia/Shanghai）格式化（≤0 → 1970-01-01），无匹配 → 空串；
 * price_list/privileges JSON 列解析（null/空白/非法 → null）；仅未禁用等级、created 升序、第 1 页 100 条。
 */
@Schema(name = "VipGradeUseListRow", description = "付费会员等级使用行（基础 15 键 + end_time/is_had_vip）")
public class VipGradeUseListRowDoc {

	@Schema(description = "付费会员等级 ID", example = "1")
	public Long vip_grade_id;

	@Schema(description = "公司 ID（库内整型）", example = "38")
	public Integer company_id;

	@Schema(description = "等级名称", example = "月度会员")
	public String grade_name;

	@Schema(description = "等级类型（关系匹配键）", example = "vip")
	public String lv_type;

	@Schema(description = "是否默认等级（布尔）", example = "false")
	public Boolean default_grade;

	@Schema(description = "是否禁用（本端点仅返回未禁用行）", example = "false")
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

	@Schema(description = "是否默认（布尔）", example = "false")
	public Boolean is_default;

	@Schema(description = "外部 ID（null → 空串）", example = "")
	public String external_id;

	@Schema(description = "到期日（yyyy-MM-dd Asia/Shanghai；有效关系 end_date 格式化，≤0 → 1970-01-01；无匹配关系 → 空串）", example = "2026-07-09")
	public String end_time;

	@Schema(description = "该用户是否持有此等级有效关系（无匹配 → false）", example = "true")
	public Boolean is_had_vip;
}