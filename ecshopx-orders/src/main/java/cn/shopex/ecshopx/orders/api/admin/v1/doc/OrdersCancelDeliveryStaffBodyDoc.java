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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；自配送取消请求体（{@code @FlexibleBody(required=false) Map}，body 通道）。
 * 证据：{@code OrderController.cancelDeliveryStaff}（:3634-3655）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；{@code resolveOrderIdForAdminCancelDeliveryStaff}（:2034-2050）：
 * merged 无 order_id 键/null/trim 空白 → BadRequestException「订单号必填」→ HTTP 200 嵌入 422。
 * 服务（AdminCancelDeliveryStaffService.cancelDeliveryStaff:52-143）Long.parseLong(trimmed)：
 * 非数字 → ResourceException「订单不存在」→ 嵌入 422。
 * company_id/operator_type/operator_id 由 JWT 注入。
 */
@Schema(
		name = "OrdersCancelDeliveryStaffBody",
		description = "自配送取消请求体（body 通道；order_id 可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersCancelDeliveryStaffBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（body 通道必填；query/form 同名键可替代，body 优先；trim 空白 → 422「订单号必填」；"
					+ "非数字 → 422「订单不存在」）",
			example = "202311010001")
	public Object order_id;
}