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
 * 仅 OpenAPI 文档；预约配置行（ReservationSettingGetService.buildResponse，恒 13 键；**条件 +limitType/limit → 15 键**）。
 * 类型证据 ReservationSetting 域（驼峰键；smsDelay 为字符串）。reservationNumLimit 为 PHP 序列化原样字符串；
 * 解析出 limit_type ∈ not_open/limit_days/limit_nums 时追加 limitType 与 limit（对应值转 Long；非法 → null）。
 */
@Schema(name = "ReservationSettingGetRow")
public class ReservationSettingGetRowDoc {

	@Schema(description = "配置 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long companyId;

	@Schema(description = "预约时间间隔（分钟）", example = "30")
	public Integer timeInterval;

	@Schema(description = "资源位名称", example = "包厢")
	public String resourceName;

	@Schema(description = "最多可提前天数", example = "7")
	public Integer maxLimitDay;

	@Schema(description = "最少可提前分钟数（字段名 Hour 实为分钟，保存校验 ≥30）", example = "60")
	public Integer minLimitHour;

	@Schema(description = "预约条件（Integer）", example = "1")
	public Integer reservationCondition;

	@Schema(description = "预约模式（1=资源位模式）", example = "1")
	public Integer reservationMode;

	@Schema(description = "取消预约最少提前分钟数", example = "30")
	public Integer cancelMinute;

	@Schema(description = "预约限制（**PHP 序列化原样字符串**，如 a:2:{s:10:\"limit_type\";s:10:\"limit_days\";s:10:\"limit_days\";i:3;}；可 null/空串/a:0:{}）")
	public String reservationNumLimit;

	@Schema(description = "到店提醒短信提前小时数（**字符串**）", example = "2")
	public String smsDelay;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "【条件键】限制类型（reservationNumLimit 解析出 limit_type 且合法才出现）",
			example = "limit_days", allowableValues = {"not_open", "limit_days", "limit_nums"})
	public String limitType;

	@Schema(description = "【条件键：limitType 存在】限制值（limit_type 对应值转 Long；非法 → null）", example = "3")
	public Long limit;
}
