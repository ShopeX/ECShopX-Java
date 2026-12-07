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
 * 仅 OpenAPI 文档；会员签到月记录成功信封（标准 ApiResult，promotions front
 * MemberSignInController.getRecords → MemberSignInQueryService.getMonthlyRecords）。
 *
 * <p>证据：data 恒 2 键 {month, days}。month 回显 yyyy-MM；
 * **days 覆盖该月每一天**（28–31 个元素，随月份而定），按日期升序。
 *
 * <p>与 /calendar 的差异：本端点日元素**多出 day_status**（buildDayMap 的 includeDayStatus=true），
 * 取值 future/signed/today/missed；其余 4 固定键 + 条件 activity_seq 与日历端一致。
 *
 * <p>month 必填且须为 yyyy-MM，否则 BadRequestException「月份参数无效」→ 类级 DINGO_422 → 嵌入 422。
 * 副作用：无（只读 SELECT；**不像 /calendar 那样触发提醒兜底写**）。
 */
@Schema(name = "PromotionsFrontSignInRecordsSuccessEnvelope")
public class PromotionsFrontSignInRecordsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "月签到记录（恒 2 键）")
	public PromotionsFrontSignInRecordsDataDoc data;

	@Schema(name = "PromotionsFrontSignInRecordsData")
	public static class PromotionsFrontSignInRecordsDataDoc {

		@Schema(description = "月份（yyyy-MM，回显归一后的入参）", example = "2026-12")
		public String month;

		@ArraySchema(
				minItems = 28,
				maxItems = 31,
				arraySchema = @Schema(description = "该月每一天（日期升序，28–31 个元素）"),
				schema = @Schema(implementation = PromotionsFrontSignInRecordDayDoc.class))
		public List<PromotionsFrontSignInRecordDayDoc> days;
	}

	@Schema(
			name = "PromotionsFrontSignInRecordDay",
			description = "月记录日元素（5 固定键 + 条件 activity_seq；比 /calendar 多 day_status）")
	public static class PromotionsFrontSignInRecordDayDoc {

		@Schema(description = "日期（yyyy-MM-dd）", example = "2026-12-07")
		public String date;

		@Schema(description = "是否已签到（**未来日恒 false**）", example = "true")
		public Boolean signed;

		@Schema(description = "当日积分（已签取记录值、未签取配置值；**≤0 或缺失 → null**）", example = "10")
		public Integer daily_points;

		@Schema(
				description = "展示文案（积分>0 → \"+{积分}\"；已签但无积分 → \"已签\"；**其余 → null**）",
				example = "+10")
		public String display;

		@Schema(
				description =
						"单日展示态（**本端点特有**）：未来日 → future；已签 → signed；今天未签 → today；过去未签 → missed",
				example = "signed",
				allowableValues = {"future", "signed", "today", "missed"})
		public String day_status;

		@Schema(description = "活动内第几次签到（**条件键**：已签且记录 activity_seq 非 null 才出现）", example = "3")
		public Integer activity_seq;
	}
}