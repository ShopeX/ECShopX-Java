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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员任务列表行（MemberTaskListService.toListItem，恒 11 键）。
 * 类型证据 MemberTask 域。task_id DESC；rewards 由 reward_config JSON 派生（券 title 查有富化）。
 */
@Schema(name = "PromotionsMemberTaskListRow")
public class PromotionsMemberTaskListRowDoc {

	@Schema(description = "任务 ID", example = "1")
	public Long task_id;

	@Schema(description = "任务名称", example = "首单奖励")
	public String name;

	@Schema(description = "一级类型码（newcomer/purchase/share/behavior；null → \"\"）", example = "newcomer")
	public String type_category;

	@Schema(description = "二级类型码（first_order/profile/single_spend/total_spend/share_order/invite_register/sign_in/browse/favorite；null → \"\"）", example = "first_order")
	public String type_detail;

	@Schema(description = "中文标签（一级 / 二级拼接，如「新人任务 / 完成首单」；未知码原样回显；均空 \"\"）", example = "新人任务 / 完成首单")
	public String type_label;

	@Schema(description = "奖励数组（reward_config JSON 解析：points>0 → {kind:points,points}；coupon_id>0 → {kind:coupon,coupon_id[,title 查有时]}；非法 JSON/空 → []）")
	public java.util.List<PromotionsMemberTaskRewardDoc> rewards;

	@Schema(description = "展示态（计算）：off_shelf≠0 或 now>end_time(>0) → expired；published=0 → draft；begin_time>0 且 now<begin → pending_start；否则 in_progress", example = "in_progress")
	public String display_status;

	@Schema(description = "开始时间（Unix 秒；**0/null → null**）", example = "1765296000")
	public Integer begin_time;

	@Schema(description = "结束时间（Unix 秒；**0/null → null**，0=永久）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "开始时间文本（yyyy-MM-dd HH:mm:ss 系统时区；0 → \"\"）", example = "2026-12-10 00:00:00")
	public String begin_time_text;

	@Schema(description = "结束时间文本（同上；0 → \"\"）", example = "2026-12-13 00:00:00")
	public String end_time_text;
}
