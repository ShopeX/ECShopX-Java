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
 * 仅 OpenAPI 文档；大转盘抽奖记录成功信封（标准 ApiResult，promotions front
 * TurntableController.getTurnLog → TurntableFrontLuckyDrawLogService.getTurnLog）。
 *
 * <p>证据：**data 直接是行数组**（无 total_count/list 包裹），无记录 → []。
 * 查询 turntable_log：user_id + act_id，**status 仅 SUCCESS / GRANT_FAILED**
 * （{@code TurntableDrawStatus.VISIBLE_IN_DRAW_LOG}，不含 PROCESSING / COST_FAILED），
 * **ORDER BY id ASC，且不分页**（page/page_size 入参被声明但服务不接收）。
 *
 * <p>行恒 13 键；prize_id/prize_title/prize_type/prize_value 均为**字符串**。副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PromotionsFrontLuckyDrawLogSuccessEnvelope",
		description = "大转盘抽奖记录成功信封（data 直接为行数组）")
public class PromotionsFrontLuckyDrawLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			arraySchema = @Schema(description = "抽奖记录行（13 键，id ASC；**不分页**；无记录 → []）"),
			schema = @Schema(implementation = PromotionsFrontLuckyDrawLogRowDoc.class))
	public List<PromotionsFrontLuckyDrawLogRowDoc> data;

	@Schema(name = "PromotionsFrontLuckyDrawLogRow", description = "抽奖记录行（13 键）")
	public static class PromotionsFrontLuckyDrawLogRowDoc {

		@Schema(description = "抽奖记录主键", example = "9001")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "会员 ID", example = "102")
		public Long user_id;

		@Schema(description = "奖项名（**字符串**，可 null）", example = "10 积分")
		public String prize_title;

		@Schema(description = "奖项类型（**字符串**，可 null）", example = "point")
		public String prize_type;

		@Schema(description = "奖项值（**字符串**，可 null）", example = "10")
		public String prize_value;

		@Schema(description = "奖项 ID（**字符串**，可 null）", example = "1")
		public String prize_id;

		@Schema(
				description = "记录状态（**本端点只返回 SUCCESS / GRANT_FAILED**）",
				example = "SUCCESS",
				allowableValues = {"SUCCESS", "GRANT_FAILED"})
		public String status;

		@Schema(description = "幂等请求号（可 null）", example = "req-20261207-0001")
		public String request_id;

		@Schema(description = "扇区下标（可 null）", example = "0")
		public Integer sector_index;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200")
		public Integer updated;

		@Schema(description = "活动 ID", example = "12")
		public Long act_id;
	}
}