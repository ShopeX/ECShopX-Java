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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；可预约时段**带标签分支**成功信封（标准 ApiResult，reservation front
 * ReservationController.getTimelist → ReservationWxappTimelistQueryService.buildResponse）。
 *
 * <p>**分支判定**：{@code labelId} 非空且不是 "0" → 本形态（**data 直接为时段数组**）。
 *
 * <p>时段 status 计算顺序：
 * <ol>
 *   <li>切片起点 ≥ now + min_limit_hour 分钟 → 1，否则 0；</li>
 *   <li>对 status=1 的切片，按**字符串比较** shift 的 beginTime ≤ 切片 begin_time &lt; endTime
 *       匹配可用资源等级；命中 → status=1 并写 {@code level}，未命中 → status=0 且**移除 level**；</li>
 *   <li>若当日存在预约记录（status ∈ system/success/not_to_shop/to_the_shop），
 *       按 begin_time 相等从 level 中**剔除已被占用的 resourceLevelId**；
 *       level 清空且原 status=1 → status 改 0；**无 level 的切片一律置 0**。</li>
 * </ol>
 *
 * <p>**休息班（typeId=-1）与 levelId 过滤不匹配的资源等级会被排除**；
 * 标签无关联资源、或资源与排班无交集 → **data 为 []**。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ReservationFrontTimelistSlotsSuccessEnvelope",
		description = "可预约时段（带标签分支）：data 直接为时段数组；无可用资源 → []")
public class ReservationFrontTimelistSlotsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**data 直接为时段数组**（无可用资源/排班 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "时段数组（无可用资源 → []）"),
			schema = @Schema(implementation = ReservationFrontTimelistSlotDoc.class))
	public List<ReservationFrontTimelistSlotDoc> data;

	/** 时段行：3 固定键 + 条件 level。 */
	@Schema(name = "ReservationFrontTimelistSlot", description = "时段（3 固定键 + 条件 level）")
	public static class ReservationFrontTimelistSlotDoc {

		@Schema(description = "时段开始文本（**HH:mm**，系统时区）", example = "09:00")
		public String begin_time;

		@Schema(description = "时段结束文本（HH:mm；= 开始 + time_interval 分钟）", example = "10:00")
		public String end_time;

		@Schema(
				description = "可预约状态：1 可约（有覆盖该时段的资源等级且未被占用）/ 0 不可约"
						+ "（早于 now+min_limit_hour、无资源覆盖、或资源已被预约占满）",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer status;

		@Schema(
				description = "**条件键（仅 status=1 且有资源覆盖时出现）**：**动态键 = resourceLevelId 字符串**，"
						+ "值为「排班当日信息 + 资源等级行」合并对象（键集见 ReservationFrontTimelistLevelValue，"
						+ "同名键以资源等级行为准）。当日已有预约的资源等级会从中剔除；剔空后本键移除且 status 置 0",
				example = "{\"3\":{\"resourceLevelId\":3,\"name\":\"高级理疗师\",\"beginTime\":\"08:00\","
						+ "\"endTime\":\"18:00\",\"typeName\":\"早班\",\"typeId\":1,\"materialId\":1}}")
		public Map<String, ReservationFrontTimelistLevelValueDoc> level;
	}
}