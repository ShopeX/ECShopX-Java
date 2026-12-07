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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；历史参与任务成功信封（标准 ApiResult，promotions front
 * MemberTasksFrontController.participations → MemberTaskFrontParticipationService.list）。
 *
 * <p>证据：data 恒 4 键 {page_no, page_size, total_count, list}（**归一后的分页值回显**）。
 * page_no = max(1,入参)；page_size = min(50, max(1,入参))（**上限 50，超限截断不报错**）。
 * total_count=0 时 list 恒 []。
 *
 * <p>行 9 固定键 + 条件 completed_at_text（completed_at>0 才出现）。
 * **grant_status 无值时为 null**；user_task_status 由 grant_status 映射
 * （pending→pending_reward、granted→rewarded、failed→reward_failed、cancelled/空/未知→**pending_reward**，
 * 因为历史列表把 resolver 的 todo 再转成 pending_reward）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(name = "PromotionsFrontMemberTaskParticipationsSuccessEnvelope")
public class PromotionsFrontMemberTaskParticipationsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "参与记录分页（恒 4 键）")
	public PromotionsFrontMemberTaskParticipationsDataDoc data;

	@Schema(name = "PromotionsFrontMemberTaskParticipationsData")
	public static class PromotionsFrontMemberTaskParticipationsDataDoc {

		@Schema(description = "当前页码（max(1,入参) 归一后回显）", example = "1")
		public Integer page_no;

		@Schema(description = "每页条数（min(50,max(1,入参)) 归一后回显，**上限 50**）", example = "20")
		public Integer page_size;

		@Schema(description = "全量参与记录数", example = "2")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "参与记录行（无记录 → []）"),
				schema = @Schema(implementation = PromotionsFrontMemberTaskParticipationRowDoc.class))
		public List<PromotionsFrontMemberTaskParticipationRowDoc> list;
	}

	@Schema(
			name = "PromotionsFrontMemberTaskParticipationRow",
			description = "参与记录行（9 固定键 + 条件 completed_at_text）")
	public static class PromotionsFrontMemberTaskParticipationRowDoc {

		@Schema(description = "完成记录 ID", example = "7001")
		public Long completion_id;

		@Schema(description = "任务 ID", example = "12")
		public Long task_id;

		@Schema(description = "任务名称", example = "浏览商品详情")
		public String name;

		@Schema(description = "任务类型文案（分类 / 细分；均未命中 → 空串）", example = "浏览 / 商品详情")
		public String type_label;

		@Schema(description = "完成时间（Unix 秒；无值 → 0）", example = "1765123200")
		public Integer completed_at;

		@Schema(
				description = "完成时间文本（**条件键**：completed_at>0 才出现；yyyy-MM-dd HH:mm:ss，Asia/Shanghai）",
				example = "2026-12-07 20:00:00")
		public String completed_at_text;

		@Schema(
				description = "发奖状态原值（pending/granted/failed/cancelled；**无值 → null**）",
				example = "granted")
		public String grant_status;

		@Schema(
				description =
						"用户任务状态（pending→pending_reward；granted→rewarded；failed→reward_failed；"
								+ "**cancelled/空/未知 → pending_reward**）",
				example = "rewarded",
				allowableValues = {"pending_reward", "rewarded", "reward_failed"})
		public String user_task_status;

		@Schema(
				description = "发奖状态中文（待发奖 / 奖励已发放 / 发放失败 / 已作废；空 → 空串；未知值原样透传）",
				example = "奖励已发放")
		public String grant_status_text;

		@ArraySchema(
				arraySchema = @Schema(description = "奖励展示项（reward_config 解析；空/非法 → []）"),
				schema = @Schema(implementation = PromotionsFrontMemberTaskRewardDisplayDoc.class))
		public List<PromotionsFrontMemberTaskRewardDisplayDoc> rewards;
	}

	/** rewards 元素：points 项 {kind,points}；coupon 项 {kind,coupon_id[,title]}。 */
	@Schema(
			name = "PromotionsFrontMemberTaskRewardDisplay",
			description =
					"奖励展示项：points 项 {kind,points}；coupon 项 {kind,coupon_id[,title]}。"
							+ "样例 [{\"kind\":\"points\",\"points\":100},{\"kind\":\"coupon\",\"coupon_id\":20,\"title\":\"满100减10\"}]")
	public static class PromotionsFrontMemberTaskRewardDisplayDoc {

		@Schema(
				description = "奖励种类（points 积分 / coupon 优惠券）",
				example = "points",
				allowableValues = {"points", "coupon"})
		public String kind;

		@Schema(description = "积分数量（**条件键**：kind=points 时出现）", example = "100")
		public Long points;

		@Schema(description = "优惠券 ID（**条件键**：kind=coupon 时出现）", example = "20")
		public Long coupon_id;

		@Schema(description = "优惠券标题（**条件键**：券名非空白才出现）", example = "满100减10")
		public String title;
	}
}