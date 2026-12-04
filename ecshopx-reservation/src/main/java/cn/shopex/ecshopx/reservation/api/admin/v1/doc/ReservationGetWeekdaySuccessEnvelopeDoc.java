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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取每年的周日期成功信封（标准 ApiResult，WorkShiftController.getEveryYearWeeks）。
 * data 恒 2 键：list（**恒 52 周**，1 月 1 日向前对齐周一，每周周一至周日 0 点纪元秒，系统时区）+ week（**今天所在周（索引 value），不在 52 周范围 → null**）。
 * today 组合日取 resolveEffectiveCalendarYear（非法年回退今年）+ 今天的月日（2 月 29 等非法组合 → nowtime=Long.MIN → week=null）。
 * 只读（权限/激活校验含 SELECT）；GET 不触发 @ShopLog。@Activated(routeAlias="work.shift.getweekday")。
 */
@Schema(name = "ReservationGetWeekdaySuccessEnvelope")
public class ReservationGetWeekdaySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public ReservationGetWeekdayDataDoc data;

	@Schema(name = "ReservationGetWeekdayData")
	public static class ReservationGetWeekdayDataDoc {

		@Schema(description = "52 周数组（value=1..52）")
		public java.util.List<ReservationGetWeekdayWeekRowDoc> list;

		@Schema(description = "今天所在周（value=索引 0..51；不在范围/日期非法 → null）")
		public ReservationGetWeekdayWeekRowDoc week;
	}
}
