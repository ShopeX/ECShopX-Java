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
 * 仅 OpenAPI 文档；获取每天预约时间段成功信封（标准 ApiResult，ReservationEveryDayTimePeriodService.buildResponse）。
 * data 双形态：命中 → 恒 3 键 {tableTitle,maxLimitDay,minLimitHour}（后两者字符串，null → 空串）；
 * **任一不满足 → 空数组 []**（shopId 空/undefined/非数字、setting 查无/timeInterval≤0、门店查无/过期/hour 空、跨公司、
 * hour 无「-」或 HH:mm 解析失败、营业止≤起、切片空——均不报错）。
 * 切片：dateDay 归一日（ISO 日/秒；非法 → epoch 0=1970-01-01）+ 门店 hour 营业窗 + timeInterval 分钟步长（系统时区）。
 * 只读；GET 不触发日志。@Activated(routeAlias="reservation.get.everydaytime")。
 */
@Schema(name = "ReservationPeriodSuccessEnvelope")
public class ReservationPeriodSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "命中 → 3 键 payload；不满足 → 空数组 []",
			oneOf = {ReservationPeriodPayloadDoc.class, java.util.List.class})
	public Object data;

	@Schema(name = "ReservationPeriodPayload")
	public static class ReservationPeriodPayloadDoc {

		@Schema(description = "表头+时段行数组（首行仅 begin=资源名）")
		public java.util.List<ReservationPeriodTableTitleRowDoc> tableTitle;

		@Schema(description = "最多提前预约天数（字符串；setting.maxLimitDay，null → 空串）", example = "7")
		public String maxLimitDay;

		@Schema(description = "最少提前预约小时数（字符串；setting.minLimitHour，null → 空串）", example = "2")
		public String minLimitHour;
	}
}
