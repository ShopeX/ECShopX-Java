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
 * 仅 OpenAPI 文档；重新开票请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceController.retryFailedInvoice}（:725-737）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id/operator_id 由 Operator JWT 注入
 * （readOperatorIdFromJwt 严格读取，缺失/非法 → 401）。
 * 服务（InvoiceRetryFailedService.retryFailedInvoice:60-114）：
 * invoice_id null → 422「发票ID缺失（invoice_id）」；String.valueOf trim 空白/"0" → 同文案；
 * Long.parseLong 失败/发票查无（id+company_id）→ 422「发票不存在」；
 * invoice_status≠failed → 422「发票状态不能重新开票」。
 */
@Schema(
		name = "OrdersInvoiceRetryFailedBody",
		description = "重新开票请求体（invoice_id 必填；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceRetryFailedBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票行 ID（必填；null/trim 空白/\"0\" → 422「发票ID缺失（invoice_id）」；非数字/查无 → 422「发票不存在」；"
					+ "须 invoice_status=failed 否则 422「发票状态不能重新开票」）",
			example = "1")
	public Object invoice_id;
}