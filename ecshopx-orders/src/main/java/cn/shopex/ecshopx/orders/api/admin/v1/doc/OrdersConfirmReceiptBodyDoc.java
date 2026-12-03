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
 * 仅 OpenAPI 文档；确认送达请求体（{@code @FlexibleBody(required=false) Map}，body 通道）。
 * 证据：{@code OrderController.confirmReceipt}（:782-795）+ {@code firstNonBlankOrderId}（:797-812）：
 * **query order_id 优先**（trim 后非空白且非 "0"），否则取 body.order_id（String.valueOf().trim()，非空白且非 "0"）；
 * 两通道均无有效值 → BadRequestException「参数有误！订单号不存在！」→ HTTP 200 嵌入 422。
 * 服务（AdminNormalOrderConfirmReceiptService.confirmReceipt:81-91）Long.parseLong(trimmed)：
 * 非数字 → ResourceException「订单号为{orderId}的订单不存在」→ 嵌入 422。
 * company_id/operator_id 由 JWT 注入。
 */
@Schema(
		name = "OrdersConfirmReceiptBody",
		description = "确认送达请求体（body 通道；query order_id 非空白且非 \"0\" 时优先，body 可省）")
public class OrdersConfirmReceiptBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（body 通道必填；query order_id 优先；trim 后须为数字字符串，"
					+ "空白/\"0\" 视为缺失 → 422「参数有误！订单号不存在！」；非数字 → 422「订单号为{orderId}的订单不存在」）",
			example = "202311010001")
	public Object order_id;
}