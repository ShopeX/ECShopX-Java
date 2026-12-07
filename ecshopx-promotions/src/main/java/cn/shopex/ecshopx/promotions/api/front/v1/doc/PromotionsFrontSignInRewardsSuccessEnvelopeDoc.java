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
 * 仅 OpenAPI 文档；会员签到奖励记录成功信封（标准 ApiResult，promotions front
 * MemberSignInController.getRewards → MemberSignInQueryService.getRewards）。
 *
 * <p>证据：data 恒 4 键 {list, total_count, page, page_size}（**list 在前**）。
 * 查询 member_signin_reward_grant：company_id + user_id + **status 恒 GRANTED**（只返回已发放），
 * activity_id>0 时追加过滤；**id DESC** 分页。
 *
 * <p>分页宽松：page 空白/非整数 → 1，否则 max(1,…)；page_size 空白/非整数 → 20，
 * 否则 **min(100, max(1,…))**（上限 100，超限被截断而非报错）。
 *
 * <p>行 4 固定键（id/record_type/reward_items/created）+ 4 条件键
 * （activity_id、activity_name、title、tier_count）。record_type 空 → 回落 tier。
 * reward_items 由 reward_snapshot JSON 解析（新格式取 reward_items 数组；旧格式由 points/coupon_id 合成；
 * 解析失败 → []），**type=coupon 且缺 title 时按 coupon_id 回填标题**。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(name = "PromotionsFrontSignInRewardsSuccessEnvelope")
public class PromotionsFrontSignInRewardsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "奖励记录分页（恒 4 键，list 在前）")
	public PromotionsFrontSignInRewardsDataDoc data;

	@Schema(name = "PromotionsFrontSignInRewardsData")
	public static class PromotionsFrontSignInRewardsDataDoc {

		@ArraySchema(
				arraySchema = @Schema(description = "已发放奖励行（id DESC；无记录 → []）"),
				schema = @Schema(implementation = PromotionsFrontSignInRewardRowDoc.class))
		public List<PromotionsFrontSignInRewardRowDoc> list;

		@Schema(description = "全量计数（分页前）", example = "2")
		public Long total_count;

		@Schema(description = "当前页码（归一后回显）", example = "1")
		public Integer page;

		@Schema(description = "每页条数（归一后回显，**上限 100**）", example = "20")
		public Integer page_size;
	}

	@Schema(name = "PromotionsFrontSignInRewardRow", description = "奖励记录行（4 固定键 + 4 条件键）")
	public static class PromotionsFrontSignInRewardRowDoc {

		@Schema(description = "发放记录 ID", example = "9001")
		public Long id;

		@Schema(
				description = "流水类型（daily 每日 / tier 档位；**DB 空值回落 tier**）",
				example = "tier",
				allowableValues = {"daily", "tier"})
		public String record_type;

		@Schema(description = "活动 ID（**条件键**：记录 activity_id 非 null 才出现）", example = "8")
		public Long activity_id;

		@Schema(description = "活动名称（**条件键**：活动存在且名称非空白才出现）", example = "双十二签到")
		public String activity_name;

		@Schema(description = "奖励标题（**条件键**：记录 title 非空白才出现）", example = "连续签到3天")
		public String title;

		@Schema(description = "档位天数（**条件键**：记录 tier_count 非 null 才出现）", example = "3")
		public Integer tier_count;

		@ArraySchema(
				arraySchema = @Schema(description = "奖励明细（快照解析；解析失败/空 → []）"),
				schema = @Schema(implementation = PromotionsFrontSignInRewardItemDoc.class))
		public List<PromotionsFrontSignInRewardItemDoc> reward_items;

		@Schema(description = "发放时间（Unix 秒）", example = "1765123200")
		public Integer created;
	}

	/**
	 * reward_items 元素：积分项恒 {type:"points", amount}；优惠券项恒 {type:"coupon", coupon_id} + 条件 title
	 * （快照无 title 时按 coupon_id 查券名回填，查不到仍缺省）。
	 * 快照为历史自由 JSON 时可能携带额外键（本服务原样透传）。
	 */
	@Schema(
			name = "PromotionsFrontSignInRewardItem",
			description =
					"奖励明细：points 项 {type,amount}；coupon 项 {type,coupon_id[,title]}。"
							+ "样例 [{\"type\":\"points\",\"amount\":100},{\"type\":\"coupon\",\"coupon_id\":20,\"title\":\"满100减10\"}]")
	public static class PromotionsFrontSignInRewardItemDoc {

		@Schema(
				description = "奖励类型（points 积分 / coupon 优惠券）",
				example = "points",
				allowableValues = {"points", "coupon"})
		public String type;

		@Schema(description = "积分数量（**条件键**：type=points 时出现）", example = "100")
		public Integer amount;

		@Schema(description = "优惠券 ID（**条件键**：type=coupon 时出现）", example = "20")
		public Long coupon_id;

		@Schema(
				description = "优惠券标题（**条件键**：快照自带或按 coupon_id 回填成功才出现）",
				example = "满100减10")
		public String title;
	}
}