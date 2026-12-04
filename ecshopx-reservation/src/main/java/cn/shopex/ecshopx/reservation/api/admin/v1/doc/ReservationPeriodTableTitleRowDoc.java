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
 * 仅 OpenAPI 文档；tableTitle 元素。**首行仅 begin=设置 resourceName（无 end 键）**；后续时段行 begin/end（HH:mm，系统时区，
 * 自门店营业开始按 timeInterval 分钟连续切片，**末段 end 可越过营业结束时刻**）。
 */
@Schema(name = "ReservationPeriodTableTitleRow")
public class ReservationPeriodTableTitleRowDoc {

	@Schema(description = "首行=资源名称（setting.resourceName，null → 空串）；时段行=段起 HH:mm", example = "10:00")
	public String begin;

	@Schema(description = "【时段行】段止 HH:mm（首行无此键；末段可越过营业结束）", example = "10:30")
	public String end;
}
