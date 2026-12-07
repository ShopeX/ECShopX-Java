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

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；可预约日期成功信封（标准 ApiResult，reservation front
 * ReservationController.getReservationDate → ReservationDateDayQueryService.buildDateDayRows）。
 *
 * <p>证据：**data 直接是行数组**（无 total_count/list 包裹），行恒 **4 键**。
 *
 * <p>生成规则：以**当前时刻**为起点，按 86400 秒步进生成
 * {@code ceil(max_limit_day)} 天（循环条件 {@code i < maxLimitDay}，配置为 null → 0 → **[]**）；
 * 公司无 reservation_setting → **[]**。
 *
 * <p>{@code endDate}（Unix 秒）**只能收窄不能放宽**：解析成功且 &gt; now 时
 * {@code maxLimitDay = min(配置值, (endDate-now)/86400)}；非数字或 ≤now → 忽略，不报错。
 *
 * <p>**timestamp 不是当日零点**，而是「当前时刻 + i×86400」，因此带当前时分秒；
 * 日期文本按 **Asia/Shanghai** 渲染。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ReservationFrontDateDaySuccessEnvelope",
		description = "可预约日期成功信封（data 直接为行数组，行 4 键；无配置 → []）")
public class ReservationFrontDateDaySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**data 直接为日期行数组**（无 total_count/list 包裹；无配置或天数为 0 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "日期行数组（4 键；无配置 → []）"),
			schema = @Schema(implementation = ReservationFrontDateDayRowDoc.class))
	public List<ReservationFrontDateDayRowDoc> data;

	@Schema(name = "ReservationFrontDateDayRow", description = "可预约日期行（4 键）")
	public static class ReservationFrontDateDayRowDoc {

		@Schema(
				description = "星期中文（周一…周日；按 Asia/Shanghai 计算，英文缩写无映射时原样输出）",
				example = "周四",
				allowableValues = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"})
		public String date_week;

		@Schema(description = "日期展示文本（**MM月dd日**，Asia/Shanghai）", example = "12月10日")
		public String date_day;

		@Schema(
				description = "时间戳（Unix 秒）：**当前时刻 + i×86400**，**不是当日零点**，带当前时分秒",
				example = "1765296000")
		public Long timestamp;

		@Schema(description = "日期（**yyyy-MM-dd**，Asia/Shanghai；提交预约的 dateDay 可直接用该值）", example = "2026-12-10")
		public String date;
	}
}