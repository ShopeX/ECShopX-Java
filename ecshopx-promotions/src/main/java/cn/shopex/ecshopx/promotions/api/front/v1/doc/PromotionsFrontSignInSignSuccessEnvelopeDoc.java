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
 * 仅 OpenAPI 文档；会员签到提交成功信封（标准 ApiResult，promotions front
 * MemberSignInController.sign → MemberSignInSignService.sign）。
 *
 * <p>证据：data 基础 3 键 {signed_today, daily_points, activity}，
 * **new_grants 为条件键**（仅「本次有成功档位发放且无任何失败」时出现）。
 * signed_today 恒 true；**daily_points 在配置积分≤0 时为 null**；
 * **activity 在无进行中活动时为 null**，否则 3 键 {id,name,progress_count}。
 *
 * <p>**副作用（写）**：INSERT member_signin_record（唯一键冲突 → 409）；
 * 配置积分>0 时加积分 + UPDATE 记录 + 记每日发放流水；有进行中活动时 UPSERT 进度行、
 * 回写 activity_id/activity_seq，并对达标档位发放奖励（写发放流水、发券/加积分）。
 */
@Schema(name = "PromotionsFrontSignInSignSuccessEnvelope")
public class PromotionsFrontSignInSignSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "签到结果")
	public PromotionsFrontSignInSignDataDoc data;

	@Schema(name = "PromotionsFrontSignInSignData")
	public static class PromotionsFrontSignInSignDataDoc {

		@Schema(description = "今日已签到（成功路径恒 true）", example = "true")
		public Boolean signed_today;

		@Schema(description = "本次获得积分（**配置积分≤0 → null**）", example = "10")
		public Integer daily_points;

		@Schema(description = "进行中活动摘要（**无进行中活动 → null**）")
		public PromotionsFrontSignInSignActivityDoc activity;

		@Schema(
				description =
						"本次新达标档位发放（**条件键**：有成功发放且无任何失败时才出现；元素 3 键 tier_count/title/reward_items）")
		@ArraySchema(
				arraySchema = @Schema(description = "本次新达标档位发放（条件键）"),
				schema = @Schema(implementation = PromotionsFrontSignInSignGrantDoc.class))
		public List<PromotionsFrontSignInSignGrantDoc> new_grants;
	}

	@Schema(name = "PromotionsFrontSignInSignActivity", description = "活动摘要（3 键）")
	public static class PromotionsFrontSignInSignActivityDoc {

		@Schema(description = "活动 ID", example = "8")
		public Long id;

		@Schema(description = "活动名称", example = "双十二签到")
		public String name;

		@Schema(description = "本人当前累计签到数（本次自增后的值）", example = "3")
		public Integer progress_count;
	}

	/** new_grants 元素：{@code MemberSignInRewardService.toGrantResponse}（3 键）。 */
	@Schema(name = "PromotionsFrontSignInSignGrant", description = "新达标档位发放（3 键）")
	public static class PromotionsFrontSignInSignGrantDoc {

		@Schema(description = "档位所需签到天数", example = "3")
		public Integer tier_count;

		@Schema(description = "档位标题", example = "连续签到3天")
		public String title;

		@ArraySchema(
				arraySchema = @Schema(description = "该档位实际发放的奖励明细"),
				schema = @Schema(implementation = PromotionsFrontSignInRewardsSuccessEnvelopeDoc.PromotionsFrontSignInRewardItemDoc.class))
		public List<PromotionsFrontSignInRewardsSuccessEnvelopeDoc.PromotionsFrontSignInRewardItemDoc> reward_items;
	}
}