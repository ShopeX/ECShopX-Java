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
 * 仅 OpenAPI 文档；会员任务统计成功信封（标准 ApiResult，MemberTaskStatsService.stats）。
 * data 恒 6 键（task_id/completion_count/completion_user_count/grant_status_counts/attributed_spend_fen/attributed_join_count）。
 * 统计口径均 voided=0；归因消费=orders_normal_orders（member_task_id=taskId、PAYED 且非 CANCEL）total_fee 分和。
 * 副作用：无（只读聚合）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_task.stats.get")。
 */
@Schema(name = "PromotionsMemberTaskStatsSuccessEnvelope")
public class PromotionsMemberTaskStatsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计数据（恒 6 键）")
	public PromotionsMemberTaskStatsDataDoc data;

	@Schema(name = "PromotionsMemberTaskStatsData")
	public static class PromotionsMemberTaskStatsDataDoc {

		@Schema(description = "任务 ID（path 回显）", example = "1")
		public Long task_id;

		@Schema(description = "完成次数（member_task_completion voided=0 COUNT）", example = "10")
		public Long completion_count;

		@Schema(description = "完成人数（voided=0 DISTINCT user_id）", example = "8")
		public Long completion_user_count;

		@Schema(description = "发奖状态计数（恒 4 键初值 0，GROUP BY 覆盖；仅统计 voided=0 completion 的 grant）")
		public PromotionsMemberTaskGrantStatusCountsDoc grant_status_counts;

		@Schema(description = "归因消费金额（分；orders_normal_orders member_task_id=taskId、PAYED 且非 CANCEL 的 total_fee 求和，COALESCE 0）", example = "99000")
		public Long attributed_spend_fen;

		@Schema(description = "归因拉新人数（voided=0 completion 的 DISTINCT invitee_user_id>0）", example = "3")
		public Long attributed_join_count;
	}

	@Schema(name = "PromotionsMemberTaskGrantStatusCounts")
	public static class PromotionsMemberTaskGrantStatusCountsDoc {

		@Schema(description = "待发放数（无则 0）", example = "0")
		public Long pending;

		@Schema(description = "已发放数（无则 0）", example = "8")
		public Long granted;

		@Schema(description = "发放失败数（无则 0）", example = "2")
		public Long failed;

		@Schema(description = "已作废数（无则 0）", example = "0")
		public Long cancelled;
	}
}