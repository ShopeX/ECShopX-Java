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
 * 仅 OpenAPI 文档；设置发票号请求体（{@code @FlexibleBody(required=false) Map}，body 通道）。
 * 证据：OrderController.updateInvoiceNumber:1740-1762 —— merged=body 先入，**query 优先覆盖**：
 * order_id query（trim 非空白且非 "0"）覆盖 body；invoice_number query（非 null，trim 后覆盖，含空白）覆盖 body。
 * AdminOrderUpdateInvoiceNumberService.updateInvoiceNumber:63-129 读取 2 键（均必填）：
 * order_id（缺失/null/空白/"0" → 422「订单号不能为空」；非数字/关联查无 → 422「无效的订单号」）、
 * invoice_number（缺失/null/空白 → 422「发票号不能为空」）。
 * order_type（trim 小写）须在 16 类白名单（service/bargain/normal_bargain/normal/service_groups/groups/
 * normal_groups/normal_seckill/service_seckill/normal_drug/normal_shopguide/normal_pointsmall/
 * normal_excard/normal_community/normal_shopadmin/normal_employee_purchase）；
 * supplier_order/membercard 及白名单外 → 422「无此类型订单！」；发票载荷 null/空白/"[]"/"{}" → 422「此订单无发票信息」。
 * company_id 由 JWT 注入（DualJwtSupport，无 ≤0 校验）。
 */
@Schema(
		name = "OrdersInvoiceNumberBody",
		description = "设置发票号请求体（order_id/invoice_number 必填；query 同名键优先覆盖 body）")
public class OrdersInvoiceNumberBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；字符串化 trim 非空且非 \"0\"；缺失/空白/\"0\" → 422「订单号不能为空」；"
					+ "非数字/关联查无 → 422「无效的订单号」；query order_id 非空白且非 \"0\" 时优先）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票号（**必填**；字符串化 trim 非空；缺失/null/空白 → 422「发票号不能为空」；"
					+ "query invoice_number 非 null 时 trim 后优先覆盖 body，空白 query 会覆盖成空串并触发 422）",
			example = "24312000000012345678")
	public Object invoice_number;
}
