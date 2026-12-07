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
 * 仅 OpenAPI 文档；用户提交预约数据成功信封（标准 ApiResult，reservation front
 * ReservationController.createReservation）。
 *
 * <p>证据：控制器恒 {@code ApiResult.ok(Map.of("status", Boolean.TRUE))} ——
 * **data 恒 1 键 status=true（布尔）**，**不返回 record_id 或任何预约详情**。
 *
 * <p>**副作用**：INSERT reservation_record（num=1、status="success"）；
 * reservation_mode=1 时先做资源校验并可能分配资源；
 * 随后**派发预约完成事件**、**异步短信/模板消息通知**、**派发到点未到店自动取消延迟 Job**。
 */
@Schema(
		name = "ReservationFrontCreateSuccessEnvelope",
		description = "提交预约成功信封（data 恒 1 键 status=true，不返回记录 ID）")
public class ReservationFrontCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ReservationFrontCreateDataDoc data;

	@Schema(name = "ReservationFrontCreateData")
	public static class ReservationFrontCreateDataDoc {

		@Schema(description = "恒布尔 true（预约记录已写入；**不返回 record_id**）", example = "true")
		public Boolean status;
	}
}