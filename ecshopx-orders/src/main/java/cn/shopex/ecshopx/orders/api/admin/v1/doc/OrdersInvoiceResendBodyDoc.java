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
 * 仅 OpenAPI 文档；重发发票邮件请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceController.resendInvoice}（:578-590）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 注入。
 * 服务（InvoiceResendEmailService.resendInvoice:60-103）：
 * id/confirm_email 均必填（isLooseEmpty:108-114 null/""/"0" 视为空，**纯空白串不算空**），
 * 任一空 → 422 i18n orders.order.required_params_missing（缺省「必要参数缺失」）；
 * id trim 后 Long.parseLong，空白/非数字/发票查无（id+company_id）→ 422 i18n orders.order.invoice_not_found
 * （缺省「OrdersBundle/Order.invoice_not_found」）；
 * invoice_status≠success 或 invoice_file_url null/空白/"0" → 422 i18n orders.order.invoice_not_success_or_no_file
 * （缺省「发票未开成功或没有发票文件」）；confirm_email trim 后发送（无格式校验）。
 */
@Schema(
		name = "OrdersInvoiceResendBody",
		description = "重发发票邮件请求体（id/confirm_email 均必填；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceResendBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票行 ID（必填；null/\"\"/\"0\" → 422「必要参数缺失」；trim 后非数字/发票查无 → 422「OrdersBundle/Order.invoice_not_found」；"
					+ "须 invoice_status=success 且有发票文件否则 422「发票未开成功或没有发票文件」）",
			example = "1")
	public Object id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "收件邮箱（必填；null/\"\"/\"0\" → 422「必要参数缺失」；trim 后发送，无格式校验）",
			example = "user@example.com")
	public Object confirm_email;
}