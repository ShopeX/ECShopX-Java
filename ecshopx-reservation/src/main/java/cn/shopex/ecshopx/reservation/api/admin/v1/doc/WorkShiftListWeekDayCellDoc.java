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
 * 仅 OpenAPI 文档；weekDay 单元格（恒 2 键）。monday..saturday=begin+i 天；sunday=end 对应日（系统时区）。
 */
@Schema(name = "WorkShiftListWeekDayCell")
public class WorkShiftListWeekDayCellDoc {

	@Schema(description = "日期（yyyy-MM-dd，系统时区）", example = "2026-12-07")
	public String ymd;

	@Schema(description = "展示文本（周N(MM-dd)）", example = "周一(12-07)")
	public String md;
}
