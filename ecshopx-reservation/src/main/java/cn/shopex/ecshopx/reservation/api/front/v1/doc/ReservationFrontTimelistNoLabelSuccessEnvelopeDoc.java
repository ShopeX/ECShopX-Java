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

/**
 * 仅 OpenAPI 文档；可预约时段**无标签分支**成功信封（标准 ApiResult，reservation front
 * ReservationController.getTimelist → ReservationWxappTimelistQueryService.buildResponse）。
 *
 * <p>**分支判定**：{@code labelId} 缺失/空白/字面 "0" → 本形态（**data 为 4 键对象**）；
 * 否则走 {@code ReservationFrontTimelistSlotsSuccessEnvelope}（**data 为时段数组**）。
 *
 * <p>{@code timeData} 为**Unix 秒切片**：从门店营业 hour 的起点按 {@code time_interval} 分钟固定步长切分，
 * **最后一片的 end 可能超过营业结束时间**（循环先加入再判断 cur≥end）。
 *
 * <p>**大量前置条件不满足时返回的是空数组 []（不是本对象）**：
 * shopId/dateDay 缺失/空白/"0"/shopId="undefined"、shopId 非数字、公司无预约配置、
 * time_interval 为空或 ≤0、门店查无、门店 hour 为空或不含 "-"、dateDay 无法解析。
 *
 * <p>副作用：无（只读 SELECT，{@code @Transactional(readOnly=true)}）。
 */
@Schema(
		name = "ReservationFrontTimelistNoLabelSuccessEnvelope",
		description = "可预约时段（无标签分支）：data 为 4 键对象；前置条件不满足时 data 为 []")
public class ReservationFrontTimelistNoLabelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "无标签分支结果（4 键）")
	public ReservationFrontTimelistNoLabelDataDoc data;

	@Schema(name = "ReservationFrontTimelistNoLabelData", description = "无标签分支数据（4 键）")
	public static class ReservationFrontTimelistNoLabelDataDoc {

		@Schema(description = "时间切片（Unix 秒；**最后一片 end 可能超出营业结束时间**；营业时段解析失败 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "时间切片（Unix 秒）"),
				schema = @Schema(implementation = ReservationFrontTimelistSliceDoc.class))
		public List<ReservationFrontTimelistSliceDoc> timeData;

		@Schema(description = "资源称谓（公司预约配置 resource_name；null → 空串）", example = "理疗师")
		public String resourceName;

		@Schema(description = "最多可预约天数（配置 max_limit_day；null → 0）", example = "7")
		public Integer maxLimitDay;

		@Schema(description = "最少提前分钟数（配置 min_limit_hour，**单位按分钟使用**；null → 0）", example = "60")
		public Integer minLimitHour;
	}

	/** 无标签分支的 Unix 秒切片（2 键）。 */
	@Schema(name = "ReservationFrontTimelistSlice", description = "时间切片（Unix 秒，2 键）")
	public static class ReservationFrontTimelistSliceDoc {

		@Schema(description = "切片开始（Unix 秒）", example = "1765328400")
		public Long begin;

		@Schema(description = "切片结束（Unix 秒；= begin + time_interval×60）", example = "1765332000")
		public Long end;
	}
}