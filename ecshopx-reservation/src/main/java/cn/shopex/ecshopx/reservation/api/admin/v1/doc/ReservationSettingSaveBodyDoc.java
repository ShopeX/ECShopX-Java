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
 * 仅 OpenAPI 文档；保存预约的详细配置请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。upsert：company 查无 INSERT，否则 updateById。
 * 必填批校验（「，」连接末尾带「，」）后再做 cancelMinute 严格整数与 minLimitHour<cancelMinute 交叉校验。
 */
@Schema(name = "ReservationSettingSaveBody")
public class ReservationSettingSaveBodyDoc {

	@Schema(description = "预约模式（**必填整数**（Number 或可 parse 字符串）；缺失 → 422「预约模式必填，」；1=资源位模式）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object reservationMode;

	@Schema(description = "预约条件（**必填整数**；缺失 → 422「预约条件必填，」）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object condition;

	@Schema(description = "预约时间间隔（分钟，**必填整数**；缺失 → 422「预约时间间隔必填，」；落库 time_interval）",
			example = "30", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object interval;

	@Schema(description = "最多可提前天数（**必填整数 ≥1**；缺失 → 422「最多可以提前的天数必填，」；＜1 → 批内「最小为1，」；非整数 → 批内「必是整数，」）",
			example = "7", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object maxLimitDay;

	@Schema(description = "到店提醒短信提前小时数（**键名 sms_delay 下划线**；必填整数 ≥1；缺失/＜1/非整数 → 批内「预约短信通知提醒必须为整数，」；"
			+ "服务层再校验（空→「预约提醒通知时间不能为空」/非整数→「预约提醒通知时间必须为整数」/＜1→「预约提醒通知时间必须不小于 1」）；落库字符串）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object sms_delay;

	@Schema(description = "最少可提前分钟数（**必填整数 ≥30**（字段名 Hour 实为分钟）；缺失 → 批内「最少可以提前的分钟数，」；＜30 → 「最小为30，」；"
			+ "非整数 → 「必为整数，」；**须 < cancelMinute** 否则 422「取消预约提前分钟数必须大于最小可预约周期值」）",
			example = "60", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object minLimitHour;

	@Schema(description = "资源位名称（**必填非空**；缺失 → 422「资源位名称必填，」；trim 落库）", example = "包厢", requiredMode = Schema.RequiredMode.REQUIRED)
	public String resourceName;

	@Schema(description = "取消预约最少提前分钟数（**必填**；缺失 → 批内「取消预约最少提前n分钟，」；**非严格整数 → 422「取消预约最少提前分钟数必须为整数」**；"
			+ "须 > minLimitHour）", example = "120", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object cancelMinute;

	@Schema(description = "预约限制类型（可选；非空时须 not_open/limit_days/limit_nums 否则批内「预约限制必填，」；"
			+ "limit_days/limit_nums 时 limit 必填数字；not_open → 清空限制（a:0:{}）；缺省不改动限制列）",
			example = "limit_days", allowableValues = {"not_open", "limit_days", "limit_nums"})
	public String limitType;

	@Schema(description = "限制值（limitType=limit_days/limit_nums 时**必填数字**否则 422「预约限制数据必须为整数」；BigDecimal longValue 截断落 PHP 序列化）",
			example = "3")
	public Object limit;
}
