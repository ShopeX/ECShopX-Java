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
 * 仅 OpenAPI 文档；指定项目预约量成功信封（标准 ApiResult，reservation front
 * ReservationController.getRecordCount → ReservationWxappGetRecordCountService.count）。
 *
 * <p>证据：控制器恒 {@code ApiResult.ok(Map.of("total_count", totalCount))} ——
 * **data 恒 1 键 total_count（Long）**。
 *
 * <p>统计口径：reservation_record 按 company_id + user_id +
 * **status ∈ {success, to_the_shop}**（**不含 not_to_shop / system**，与「可用预约项目」的占用统计口径不同）。
 *
 * <p>**rights_id 缺省语义特殊**：缺失/空白 → 统计 **rights_id IS NULL** 的记录（即无权益预约），
 * **不是统计全部**；传值则按该 rights_id 等值统计。
 *
 * <p>副作用：无（只读 SELECT COUNT）。
 */
@Schema(
		name = "ReservationFrontRecordCountSuccessEnvelope",
		description = "指定项目预约量成功信封（data 恒 1 键 total_count；status 仅 success/to_the_shop）")
public class ReservationFrontRecordCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ReservationFrontRecordCountDataDoc data;

	@Schema(name = "ReservationFrontRecordCountData")
	public static class ReservationFrontRecordCountDataDoc {

		@Schema(
				description = "预约记录数（company_id + user_id + status ∈ success/to_the_shop；"
						+ "**rights_id 缺省时只统计 rights_id IS NULL 的记录**；无记录 → 0）",
				example = "3")
		public Long total_count;
	}
}