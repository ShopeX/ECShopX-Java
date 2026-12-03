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
 * 仅 OpenAPI 文档；自配送员确认请求体（{@code @FlexibleBody(required=false) Map}，body 通道）。
 * 证据：{@code OrderController.confirmDeliveryStaff}（:3696-3732）：
 * order_id **query 优先**（firstNonBlankOrderId：query trim 非空白且非 "0"，否则 body.order_id 字符串化 trim 非空白且非 "0"）；
 * self_delivery_operator_id **query 优先**（firstNonBlankSelfDeliveryOperatorId:3734-3754：query trim 非空白〔无 "0" 排除〕，
 * 否则 body 键字符串化 trim 非空白）；两键均业务必填：
 * order_id 两通道均无效 → BadRequestException「订单号必填」；
 * self_delivery_operator_id 缺失/空白 → BadRequestException「必须选择一个配送员」；Long.parseLong 失败 → 同文案。
 * 服务（AdminConfirmDeliveryStaffService.confirmDeliveryStaff:54-172）：非数字订单号 → 422「订单不存在」。
 * company_id/operator_type/operator_id 由 JWT 注入。
 */
@Schema(
		name = "OrdersDeliveryStaffConfirmBody",
		description = "自配送员确认请求体（body 通道；两键 query 优先，query 无效时回退 body；走 body 时两键必填）")
public class OrdersDeliveryStaffConfirmBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（body 通道必填；query order_id trim 非空白且非 \"0\" 时优先；两通道均无效 → 422「订单号必填」；"
					+ "非数字 → 422「订单不存在」）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "配送员操作员 ID（body 通道必填；query self_delivery_operator_id trim 非空白时优先；"
					+ "缺失/空白/非数字 → 422「必须选择一个配送员」；须为本公司有效配送员账号否则 422「选择的配送员不存在，请确认」）",
			example = "2")
	public Object self_delivery_operator_id;
}