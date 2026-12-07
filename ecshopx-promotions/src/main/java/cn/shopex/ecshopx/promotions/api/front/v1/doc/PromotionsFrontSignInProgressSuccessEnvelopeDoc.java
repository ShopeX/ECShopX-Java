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
 * 仅 OpenAPI 文档；会员签到活动进度成功信封（标准 ApiResult，promotions front
 * MemberSignInController.getActivityProgress → MemberSignInQueryService.getActivityProgress）。
 *
 * <p>证据：data 恒 2 键 {progress_count, activity}。
 * **无进行中活动时 → {progress_count:0, activity:null}**（键仍在）。
 * 活动取该公司**第一条进行中**（begin ≤ now ≤ end 语义由 MemberSigninActivityDisplay 判定）的活动。
 *
 * <p>progress_count 取 member_signin_activity_progress 单行（无行/null → 0）；
 * period_days = 结束日 − 开始日 + 1（按公司业务时区的自然日）。
 * tiers 按 tier_count 升序；**points_reward / coupon_summary 为条件键**（值 >0 才出现），
 * coupon_summary.title 也是条件键（标题非空白才出现）。
 *
 * <p>tier.status：progress < tier_count 或无发放记录 → not_reached；发放 PENDING → processing；
 * FAILED → failed；其余 → granted。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(name = "PromotionsFrontSignInProgressSuccessEnvelope")
public class PromotionsFrontSignInProgressSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "签到进度（恒 2 键）")
	public PromotionsFrontSignInProgressDataDoc data;

	@Schema(name = "PromotionsFrontSignInProgressData")
	public static class PromotionsFrontSignInProgressDataDoc {

		@Schema(description = "本人当前活动累计签到数（无进行中活动或无进度行 → 0）", example = "3")
		public Integer progress_count;

		@Schema(description = "进行中的签到活动（**无进行中活动时该键值为 null**）")
		public PromotionsFrontSignInActivityDoc activity;
	}

	@Schema(name = "PromotionsFrontSignInActivity", description = "签到活动（7 键）")
	public static class PromotionsFrontSignInActivityDoc {

		@Schema(description = "活动 ID", example = "8")
		public Long id;

		@Schema(description = "活动名称", example = "双十二签到")
		public String name;

		@Schema(description = "开始时间（Unix 秒；null → 0）", example = "1765296000")
		public Long begin_time;

		@Schema(description = "结束时间（Unix 秒；null → 0）", example = "1765555200")
		public Long end_time;

		@Schema(description = "本人累计签到数（同外层 progress_count）", example = "3")
		public Integer progress_count;

		@Schema(description = "活动周期天数（结束日 − 开始日 + 1，按公司业务时区）", example = "4")
		public Integer period_days;

		@ArraySchema(
				arraySchema = @Schema(description = "奖励档位（tier_count 升序；无档位 → []）"),
				schema = @Schema(implementation = PromotionsFrontSignInTierDoc.class))
		public List<PromotionsFrontSignInTierDoc> tiers;
	}

	@Schema(name = "PromotionsFrontSignInTier", description = "签到奖励档位（2 固定键 + 2 条件键）")
	public static class PromotionsFrontSignInTierDoc {

		@Schema(description = "档位所需签到天数", example = "3")
		public Integer tier_count;

		@Schema(description = "积分奖励（**条件键**：配置值 >0 才出现）", example = "100")
		public Integer points_reward;

		@Schema(description = "优惠券摘要（**条件键**：coupon_id >0 才出现）")
		public PromotionsFrontSignInCouponSummaryDoc coupon_summary;

		@Schema(
				description =
						"档位状态：progress<tier_count 或无发放记录 → not_reached；发放 PENDING → processing；FAILED → failed；其余 → granted",
				example = "granted",
				allowableValues = {"not_reached", "processing", "granted", "failed"})
		public String status;
	}

	@Schema(name = "PromotionsFrontSignInCouponSummary", description = "优惠券摘要（id 固定 + title 条件）")
	public static class PromotionsFrontSignInCouponSummaryDoc {

		@Schema(description = "优惠券 ID", example = "20")
		public Long id;

		@Schema(description = "优惠券标题（**条件键**：标题非空白才出现）", example = "满100减10")
		public String title;
	}
}