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
 * 仅 OpenAPI 文档；会员签到自然周日历成功信封（标准 ApiResult，promotions front
 * MemberSignInController.getCalendar → MemberSignInCalendarService.getCalendar）。
 *
 * <p>证据：data 基础 5 键 {week_start, week_end, signed_today, rule_desc, days}，
 * **current_activity_id 为条件键**（存在进行中活动才出现）。days **恒 7 元素**（周一→周日）。
 *
 * <p>week_start 缺省取「今天所在周的周一」（公司业务时区）；显式传值须为 **yyyy-MM-dd 且确为周一**，
 * 否则 BadRequestException「周起始日期无效」（类级 DINGO_422 → 嵌入 422）。
 *
 * <p>日元素 4 固定键 + 条件 activity_seq；**daily_points 与 display 均可为 null**
 * （未签且未配置积分 → null；已签但积分≤0 → daily_points=null、display="已签"）。
 *
 * <p>**副作用（GET 但有写）**：入口先调用 {@code reminderPushService.ensureArmed}，
 * 内部可能 **UPDATE 签到提醒行并派发延迟推送 Job**（异常被吞，不影响响应）。
 */
@Schema(name = "PromotionsFrontSignInCalendarSuccessEnvelope")
public class PromotionsFrontSignInCalendarSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "自然周日历")
	public PromotionsFrontSignInCalendarDataDoc data;

	@Schema(name = "PromotionsFrontSignInCalendarData")
	public static class PromotionsFrontSignInCalendarDataDoc {

		@Schema(description = "周起始日（yyyy-MM-dd，周一）", example = "2026-12-07")
		public String week_start;

		@Schema(description = "周结束日（yyyy-MM-dd，周日）", example = "2026-12-13")
		public String week_end;

		@Schema(description = "今天是否已签到", example = "true")
		public Boolean signed_today;

		@Schema(description = "进行中活动 ID（**条件键**：无进行中活动时不出现）", example = "8")
		public Long current_activity_id;

		@Schema(description = "积分规则说明（无配置 → 空串）", example = "连续签到有额外奖励")
		public String rule_desc;

		@ArraySchema(
				minItems = 7,
				maxItems = 7,
				arraySchema = @Schema(description = "自然周 7 天（周一→周日）"),
				schema = @Schema(implementation = PromotionsFrontSignInCalendarDayDoc.class))
		public List<PromotionsFrontSignInCalendarDayDoc> days;
	}

	@Schema(name = "PromotionsFrontSignInCalendarDay", description = "日历日元素（4 固定键 + 条件 activity_seq）")
	public static class PromotionsFrontSignInCalendarDayDoc {

		@Schema(description = "日期（yyyy-MM-dd）", example = "2026-12-07")
		public String date;

		@Schema(description = "是否已签到（**未来日恒 false**）", example = "true")
		public Boolean signed;

		@Schema(
				description = "当日积分（已签取记录值、未签取配置值；**≤0 或缺失 → null**）",
				example = "10")
		public Integer daily_points;

		@Schema(
				description = "展示文案（积分>0 → \"+{积分}\"；已签但无积分 → \"已签\"；**其余 → null**）",
				example = "+10")
		public String display;

		@Schema(description = "活动内第几次签到（**条件键**：已签且记录 activity_seq 非 null 才出现）", example = "3")
		public Integer activity_seq;
	}
}