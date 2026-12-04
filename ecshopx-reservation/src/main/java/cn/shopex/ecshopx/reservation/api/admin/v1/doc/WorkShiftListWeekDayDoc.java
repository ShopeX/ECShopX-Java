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
 * 仅 OpenAPI 文档；data.weekDay——固定 7 键周日历（monday..sunday；**标签固定周一..周日，与真实星期无关**：
 * monday=begin、tuesday=begin+1 天…saturday=begin+5 天、sunday=end）。
 */
@Schema(name = "WorkShiftListWeekDay")
public class WorkShiftListWeekDayDoc {

	@Schema(description = "begin 当日（标签固定周一）")
	public WorkShiftListWeekDayCellDoc monday;

	@Schema(description = "begin+1 天")
	public WorkShiftListWeekDayCellDoc tuesday;

	@Schema(description = "begin+2 天")
	public WorkShiftListWeekDayCellDoc wednesday;

	@Schema(description = "begin+3 天")
	public WorkShiftListWeekDayCellDoc thursday;

	@Schema(description = "begin+4 天")
	public WorkShiftListWeekDayCellDoc friday;

	@Schema(description = "begin+5 天")
	public WorkShiftListWeekDayCellDoc saturday;

	@Schema(description = "end 当日（标签固定周日）")
	public WorkShiftListWeekDayCellDoc sunday;
}
