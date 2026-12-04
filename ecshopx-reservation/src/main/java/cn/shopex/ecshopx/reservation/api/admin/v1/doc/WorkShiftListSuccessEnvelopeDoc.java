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
 * 仅 OpenAPI 文档；排班列表成功信封（标准 ApiResult，WorkShiftListService.getListWorkShift）。
 * data：weekDay 恒 7 键；**有 active 资源位才追加 resourceLevel 数组**（无 → data 仅 weekDay）。
 * 星期单元格来源：区间内 DB 排班（work_date DESC 同星期取最新）＞ 门店默认排班占位（default_work_shift PHP/JSON 解析，失败 → 422「默认排班数据解析失败」）；
 * 类型信息覆写（休息/查无 → 休息 4 键）。只读。@Activated(routeAlias="work.shift.getlist")。
 */
@Schema(name = "WorkShiftListSuccessEnvelope")
public class WorkShiftListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（weekDay 恒有；resourceLevel 条件）")
	public WorkShiftListDataDoc data;

	@Schema(name = "WorkShiftListData")
	public static class WorkShiftListDataDoc {

		@Schema(description = "周日历（固定 7 键）")
		public WorkShiftListWeekDayDoc weekDay;

		@Schema(description = "【条件键：有 active 资源位】资源位+排班行数组")
		public java.util.List<WorkShiftListResourceRowDoc> resourceLevel;
	}
}
