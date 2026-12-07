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

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；可预约时段 {@code level} 映射的**值对象**
 * （{@code WorkShiftListService} 当日排班 + {@code ResourceLevelListByMaterialService} 资源等级行合并，
 * 顺序为 {@code new LinkedHashMap<>(shiftDay)} 后 {@code putAll(resourceRow)} → **同名键以资源等级行为准**）。
 *
 * <p>**恒在的键**：
 * <ul>
 *   <li>排班侧：id / companyId / shopId / resourceLevelId / shiftTypeId（占位行 id=0）
 *       + 班次类型 typeName / beginTime / endTime / typeId；</li>
 *   <li>资源等级侧（覆盖同名）：resourceLevelId / companyId / shopId / shopName / name /
 *       description / status / imageUrl / quantity / created / updated / materialId。</li>
 * </ul>
 *
 * <p>**条件键**：workDate（仅真实排班行有，占位行没有）、班次类型的 companyId/status/created/updated
 * （休息班兜底只有 typeName/beginTime/endTime/typeId 四键）。
 *
 * <p>**休息班已被上游剔除**（typeId=-1），故实际出现的 typeName 为真实班次名；
 * beginTime/endTime 用于与时段 begin_time 做**字符串比较**。
 */
@Schema(
		name = "ReservationFrontTimelistLevelValue",
		description = "level 映射值：当日排班 + 资源等级行合并（同名以资源等级行为准）")
public class ReservationFrontTimelistLevelValueDoc {

	@Schema(description = "排班记录 ID（**占位行为 0**）", example = "701")
	public Long id;

	@Schema(description = "公司 ID（**资源等级侧为字符串**，覆盖排班侧数值）", example = "38")
	public Object companyId;

	@Schema(description = "门店 ID（**资源等级侧为字符串**）", example = "12")
	public Object shopId;

	@Schema(description = "资源等级 ID（两侧同值）", example = "3")
	public Long resourceLevelId;

	@Schema(description = "班次类型 ID（排班侧 shiftTypeId；休息班为 -1，已被上游剔除）", example = "1")
	public Long shiftTypeId;

	@Schema(description = "排班日期（Unix 秒；**条件键：仅真实排班行有，占位行无**）", example = "1765296000")
	public Long workDate;

	@Schema(description = "班次类型 ID（与 shiftTypeId 对应；休息班为字符串 \"-1\"）", example = "1")
	public Object typeId;

	@Schema(description = "班次名（休息班兜底为「休息」）", example = "早班")
	public String typeName;

	@Schema(description = "班次开始时间文本（HH:mm；**与时段 begin_time 做字符串比较**）", example = "08:00")
	public String beginTime;

	@Schema(description = "班次结束时间文本（HH:mm）", example = "18:00")
	public String endTime;

	@Schema(description = "门店名（资源等级侧）", example = "示例门店")
	public String shopName;

	@Schema(description = "资源等级名", example = "高级理疗师")
	public String name;

	@Schema(description = "资源等级描述", example = "10 年经验")
	public String description;

	@Schema(description = "资源等级状态（**查询已限定 active**）", example = "active")
	public String status;

	@Schema(description = "资源等级图片", example = "https://cdn.example.com/level.jpg")
	public String imageUrl;

	@Schema(description = "数量（**字符串列**，缺省 \"1\"）", example = "1")
	public String quantity;

	@Schema(description = "创建时间（Unix 秒；资源等级侧）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；资源等级侧）", example = "1764806400")
	public Integer updated;

	@Schema(description = "预约项目（标签）ID = 入参 labelId", example = "1")
	public Long materialId;
}