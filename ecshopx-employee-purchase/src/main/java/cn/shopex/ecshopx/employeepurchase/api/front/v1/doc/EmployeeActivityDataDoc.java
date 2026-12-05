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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；员工内购活动 data（buildActivityData）。固定 20 键：额度三元组 3 + 活动展示 11 + 口令摘要 3 + passphrase_user_verified + is_employee/is_relative；条件键：enterprise_id/invited_num（员工命中）或 enterprise_id（亲友命中）、extraTips（口令准入软失败文案，此时额度三元组全 0）。purchase_mode cash/prepaid_point（新契约）或空（旧活动）；prepaid_point 时 if_relative_join 恒 0。
 */
@Schema(name = "EmployeeActivityData")
public class EmployeeActivityDataDoc {

	@Schema(description = "额度上限（分；新契约取企业 per_capita_limitfee；口令活动取企业口令额度；未准入 0）", example = "100000")
	public Integer limit_fee;

	@Schema(description = "已用额度（分；if_share_limitfee 时含亲友共享合计）", example = "20000")
	public Long aggregate_fee;

	@Schema(description = "剩余额度（分；limit-aggregate，可为负）", example = "80000")
	public Integer left_fee;

	@Schema(description = "活动 id", example = "5")
	public Long activity_id;

	@Schema(description = "活动名", example = "员工内购节")
	public String name;

	@Schema(description = "活动标题", example = "内购专场")
	public String title;

	@Schema(description = "活动图", nullable = true)
	public String pic;

	@Schema(description = "分享图", nullable = true)
	public String share_pic;

	@Schema(description = "购买模式（cash/prepaid_point；旧活动可 null）", example = "cash", nullable = true)
	public String purchase_mode;

	@Schema(description = "模式文案（现金/预充点数/空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "亲友可参与（0/1；prepaid_point 恒 0）", example = "1")
	public Integer if_relative_join;

	@Schema(description = "邀请上限（null → 0）", example = "3")
	public Integer invite_limit;

	@Schema(description = "亲友邀请开始时间（秒，可 null）", nullable = true, example = "1767225600")
	public Integer relative_begin_time;

	@Schema(description = "亲友邀请结束时间（秒，可 null）", nullable = true, example = "1767830400")
	public Integer relative_end_time;

	@Schema(description = "口令活动开关（0/1）", example = "0")
	public Integer is_passphrase_enabled;

	@Schema(description = "口令参与名额（未启用/无企业配置 → null）", nullable = true)
	public Integer passphrase_participate_quota;

	@Schema(description = "口令额度（分；未启用/无配置 → null）", nullable = true)
	public Integer passphrase_limitfee;

	@Schema(description = "当前用户口令已验证（0/1，Redis）", example = "0")
	public Integer passphrase_user_verified;

	@Schema(description = "是否员工（0/1）", example = "1")
	public Integer is_employee;

	@Schema(description = "是否亲友（0/1；员工命中时恒 0）", example = "0")
	public Integer is_relative;

	@Schema(description = "企业 id（**仅员工或亲友命中时出现**）", example = "2")
	public Long enterprise_id;

	@Schema(description = "已邀请亲友数（**仅员工命中时出现**）", example = "1")
	public Long invited_num;

	@Schema(description = "口令准入软失败提示（**仅准入失败时出现**，此时额度全 0）", example = "请先验证口令")
	public String extraTips;
}
