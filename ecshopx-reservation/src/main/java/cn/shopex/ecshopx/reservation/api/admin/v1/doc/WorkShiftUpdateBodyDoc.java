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
 * 仅 OpenAPI 文档；编辑排班请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。5 键必填批（全角「，」连接无尾逗号）→ 数字解析 → 日期解析 → 未来校验 → 门店/班次/定位校验。
 */
@Schema(name = "WorkShiftUpdateBody")
public class WorkShiftUpdateBodyDoc {

	@Schema(description = "排班 ID（**必填**；非数字 → 422「id 格式无效」；与 company+shop+resource+work_date 五条件定位，查无/UPDATE 0 行 → 422「排班不存在」）",
			example = "8", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object id;

	@Schema(description = "门店 ID（**必填 long**；非数字 → 422「shopId 格式无效」；门店查无/跨公司 → 422「您预约的门店不存在」；过期 → 422「店铺已经过期，无法完成排班」）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object shopId;

	@Schema(description = "班次类型 ID（**必填**；**-1=休息（00:00-23:59，跳过营业窗校验）**；非数字 → 422「shiftTypeId 格式无效」；"
			+ "类型查无 → 按休息时段但保留原 ID；**班次须在门店 hour 营业窗内**否则 422「排班时间超出门店开店时间:{hour}」）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object shiftTypeId;

	@Schema(description = "资源位 ID（**必填 long**；非数字 → 422「resourceLevelId 格式无效」；参与定位条件）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object resourceLevelId;

	@Schema(description = "排班日（**必填 yyyy-MM-dd**（系统时区当日 0 点秒）；格式非法 → 422「dateDay 日期格式无效，需为 yyyy-MM-dd」；"
			+ "**0 点秒 ≤now → 422「历史排班不可编辑」（当天也不可编辑）**；参与定位条件）",
			example = "2026-12-10", requiredMode = Schema.RequiredMode.REQUIRED)
	public String dateDay;
}
