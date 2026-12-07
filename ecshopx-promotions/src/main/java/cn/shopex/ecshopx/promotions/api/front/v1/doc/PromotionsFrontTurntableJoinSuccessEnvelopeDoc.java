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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；参与大转盘（GET 兼容）成功信封（标准 ApiResult，promotions front
 * TurntableController.joinTurntableGet → TurntableFrontJoinTurntableService.joinTurntable
 * → TurntableDrawResponseMapper.fromLog / processing）。
 *
 * <p>证据：{@code data} 有**两种形态**：
 * <ul>
 *   <li><b>终态</b>（{@code fromLog}）：固定 10 键
 *       activityId/recordId/requestId/status/prizeId/sectorIndex/prizeType/prizeTitle/costPoints/isWin，
 *       另加 **条件键 remainPoints**（积分账户存在时）与 **条件键 messageCode**（log.error_code 非空时），
 *       最多 12 键。status ∈ SUCCESS / GRANT_FAILED / COST_FAILED（PROCESSING 走另一形态）。</li>
 *   <li><b>在途</b>（{@code processing}）：**只有 4 键** activityId/recordId/requestId/status=PROCESSING，
 *       **无奖项字段、无 isWin**。出现在发奖结果 UNKNOWN 需补偿续跑时。</li>
 * </ul>
 *
 * <p>**幂等**：同 (company_id, user_id, act_id, requestId) 已有记录 → 直接回放该记录，
 * **不再校验活动状态/次数/积分**（活动已结束也能回放旧结果）；插入撞唯一键时同样回放。
 *
 * <p>**isWin** = status==SUCCESS 且 prizeType 非空且 != "thanks"（忽略大小写）。
 * 券/券包不可发放或当日库存耗尽会**降级为谢谢惠顾**（sectorIndex 改为 thanks 扇区），此时 isWin=false。
 *
 * <p>**副作用（GET 但有写）**：写 turntable_log（PROCESSING → 分步推进 → 终态）、
 * 次数表 turntable_user_count / turntable_user_day_count（CAS 预占，失败回滚）、
 * 奖项当日库存预占（Redis/DB，失败回滚）、**扣减积分**、
 * 中奖发奖（加积分 / 发优惠券 / 发券包）。
 */
@Schema(
		name = "PromotionsFrontTurntableJoinSuccessEnvelope",
		description = "参与大转盘成功信封（data 终态 10–12 键，或在途仅 4 键）")
public class PromotionsFrontTurntableJoinSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "抽奖结果（终态或在途两种形态）")
	public PromotionsFrontTurntableJoinDataDoc data;

	@Schema(
			name = "PromotionsFrontTurntableJoinData",
			description =
					"抽奖结果：终态 10 固定键 + 条件 remainPoints/messageCode；"
							+ "**status=PROCESSING 时只有 activityId/recordId/requestId/status 四键**")
	public static class PromotionsFrontTurntableJoinDataDoc {

		@Schema(description = "活动 ID（log.act_id；PROCESSING 且 act_id 为空时为 0）", example = "12")
		public Long activityId;

		@Schema(description = "抽奖记录 ID（turntable_log.id）", example = "9001")
		public Long recordId;

		@Schema(description = "幂等请求号（原样回显，trim 后 ≤64 字符）", example = "req-20261207-0001")
		public String requestId;

		@Schema(
				description =
						"记录状态（log.status 空白时兜底 SUCCESS）。"
								+ "**PROCESSING 表示在途**，此时 data 只有 4 键，须用 requestId 调抽奖结果查询续查",
				example = "SUCCESS",
				allowableValues = {"SUCCESS", "GRANT_FAILED", "COST_FAILED", "PROCESSING"})
		public String status;

		@Schema(
				description = "奖项 ID（**字符串**；谢谢惠顾降级后为 thanks 奖项的 prize_id；PROCESSING 形态无此键）",
				example = "1")
		public String prizeId;

		@Schema(description = "中奖扇区序号（0 起；降级为谢谢惠顾时改为 thanks 扇区；PROCESSING 形态无此键）", example = "0")
		public Integer sectorIndex;

		@Schema(
				description = "奖品类型（thanks 谢谢惠顾 / points 积分 / coupon 优惠券 / coupons 券包；PROCESSING 形态无此键）",
				example = "points",
				allowableValues = {"thanks", "points", "coupon", "coupons"})
		public String prizeType;

		@Schema(
				description = "奖品标题（奖项 fonts.text 优先，否则 name / prize_title；均无 → 空串；PROCESSING 形态无此键）",
				example = "10 积分")
		public String prizeTitle;

		@Schema(description = "本次消耗积分（活动 cost_value，落库时写入；PROCESSING 形态无此键）", example = "10")
		public Long costPoints;

		@Schema(
				description = "**条件键**：抽奖后剩余积分（point_member 行存在才出现；无积分账户则本键不存在）",
				example = "990")
		public Long remainPoints;

		@Schema(
				description = "是否中奖（status==SUCCESS 且 prizeType 非空且非 thanks；PROCESSING 形态无此键）",
				example = "true")
		public Boolean isWin;

		@Schema(
				description =
						"**条件键**：稳定错误码（log.error_code 非空才出现）。"
								+ "GRANT_FAILED → LUCKY_DRAW_GRANT_FAILED；COST_FAILED → LUCKY_DRAW_COST_FAILED "
								+ "或次数超限码 LUCKY_DRAW_TOTAL_LIMIT / LUCKY_DRAW_DAILY_LIMIT",
				example = "LUCKY_DRAW_GRANT_FAILED",
				allowableValues = {
					"LUCKY_DRAW_GRANT_FAILED",
					"LUCKY_DRAW_COST_FAILED",
					"LUCKY_DRAW_TOTAL_LIMIT",
					"LUCKY_DRAW_DAILY_LIMIT"
				})
		public String messageCode;
	}
}