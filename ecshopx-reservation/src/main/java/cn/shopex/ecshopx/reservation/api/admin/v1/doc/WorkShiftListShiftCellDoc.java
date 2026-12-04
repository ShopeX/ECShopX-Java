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
 * 仅 OpenAPI 文档；resourceLevel 行内 monday..sunday 单元格（**键仅出现的星期**，Monday 优先序）。三形态：
 * ① DB 排班命中：id/companyId/shopId/resourceLevelId/workDate/shiftTypeId（+created/updated 非 null 才出现）+ 类型覆写键；
 * ② 默认排班占位（无 DB 行）：id=0/companyId/shopId/resourceLevelId/shiftTypeId（默认 typeId 归一，空/非法 → -1）+ 类型覆写键；
 * ③ 类型覆写键（**覆盖同名 DB 键**）：typeId/companyId/typeName/beginTime/endTime/status（+created/updated 非 null 才出现）；
 * shiftTypeId=-1/非法/类型查无 → 休息形态（typeName=休息、beginTime=00:00、endTime=23:59、typeId **字符串 -1**，仅 4 键覆写）。
 */
@Schema(name = "WorkShiftListShiftCell")
public class WorkShiftListShiftCellDoc {

	@Schema(description = "排班 ID（DB 行真实 ID；默认占位 0；休息覆写不含此键时沿用底层值）", example = "8")
	public Long id;

	@Schema(description = "公司 ID（DB/占位为 Long；类型覆写命中真实类型时为类型行 companyId）", example = "1")
	public Long companyId;

	@Schema(description = "门店 ID（DB/占位形态）", example = "5")
	public Long shopId;

	@Schema(description = "资源位 ID（DB/占位形态）", example = "3")
	public Long resourceLevelId;

	@Schema(description = "【条件键：DB 行】排班日（Unix 秒）", example = "1765332000")
	public Long workDate;

	@Schema(description = "排班类型 ID（DB 行原值；占位=默认 typeId 归一 Long，空/非法 → -1）", example = "2")
	public Long shiftTypeId;

	@Schema(description = "【条件键】类型覆写 typeId（真实类型 Long；**休息 → 字符串 -1**）", example = "2")
	public Object typeId;

	@Schema(description = "类型名（覆写；休息=休息）", example = "早班")
	public String typeName;

	@Schema(description = "上班时间（覆写；休息=00:00）", example = "09:00")
	public String beginTime;

	@Schema(description = "下班时间（覆写；休息=23:59）", example = "18:00")
	public String endTime;

	@Schema(description = "【条件键：真实类型】类型状态（valid/invalid）", example = "valid")
	public String status;

	@Schema(description = "【条件键：非 null】创建时间（DB 排班行或类型行，覆写后为类型行值）", example = "1764806400")
	public Integer created;

	@Schema(description = "【条件键：非 null】更新时间（同上）", example = "null")
	public Integer updated;
}
