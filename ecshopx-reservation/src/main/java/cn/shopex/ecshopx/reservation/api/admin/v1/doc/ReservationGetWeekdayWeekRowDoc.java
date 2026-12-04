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
 * 仅 OpenAPI 文档；周行（list 元素与 data.week 同构，3 键）。value 双语义：**list 行=周序号 1..52；data.week=数组索引 0..51**。
 * label=起止纪元秒拼接（周日 0 点，系统时区）；name=MM月dd日-MM月dd日（Locale.CHINA）。
 */
@Schema(name = "ReservationGetWeekdayWeekRow")
public class ReservationGetWeekdayWeekRowDoc {

	@Schema(description = "list 行=周序号（1..52）；data.week=索引（0..51）", example = "1")
	public Integer value;

	@Schema(description = "起止纪元秒拼接（周一 0 点-周日 0 点，系统时区）", example = "1766937600-1767456000")
	public String label;

	@Schema(description = "中文日期区间（MM月dd日-MM月dd日）", example = "12月29日-01月04日")
	public String name;
}
