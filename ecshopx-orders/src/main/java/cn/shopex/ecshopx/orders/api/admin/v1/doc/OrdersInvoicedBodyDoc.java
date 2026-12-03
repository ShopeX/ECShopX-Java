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
 * 仅 OpenAPI 文档；设置开票状态请求体（{@code @FlexibleBody(required=false) Map}，body 通道）。
 * 证据：OrderController.setInvoiced:1768-1796 —— merged=body 先入，**query 优先覆盖**：
 * order_id query（trim 非空白且非 "0"）覆盖 body；status query（非 null，含空白原值）覆盖 body。
 * AdminOrderSetInvoicedService.setInvoiced:49-89 读取 2 键（均必填）：
 * order_id（缺失/null/空白/"0" → 422「订单号不能为空」；非数字 → 422「无效的订单号」）、
 * status（缺失/null/空白 → 422「状态不能为空」；invoicedFlagFromStatus:150-153：trim 等于 "true"/"1" → true，
 * **其余任意值静默 → false，不报错**）。
 * supplier 会话（operator_type=supplier）按 supplier_id=operator_id 更新 supplier_order；否则更新 orders_normal_orders
 * （membercard 拒绝；发票载荷 null/空白/"[]"/"{}" → 422「此订单无发票信息」）。
 * company_id/operator_type/operator_id 由 JWT 注入。
 */
@Schema(
		name = "OrdersInvoicedBody",
		description = "设置开票状态请求体（order_id/status 必填；query 同名键优先覆盖 body）")
public class OrdersInvoicedBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；字符串化 trim 非空且非 \"0\"；缺失/空白/\"0\" → 422「订单号不能为空」；"
					+ "非数字/关联查无 → 422「无效的订单号」；query order_id 非空白且非 \"0\" 时优先）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "开票状态（**必填**；缺失/null/空白 → 422「状态不能为空」；trim 等于 \"true\"/\"1\" → 已开票 true，"
					+ "**其余任意值静默 → 未开票 false（不报错）**；query status 非 null 时优先，含空白原值）",
			example = "1")
	public Object status;
}