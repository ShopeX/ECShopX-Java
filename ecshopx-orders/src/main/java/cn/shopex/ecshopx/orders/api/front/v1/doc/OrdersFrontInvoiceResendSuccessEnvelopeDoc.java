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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 重发发票邮箱成功信封（标准 ApiResult，front UserInvoiceController.resendInvoiceEmail）。
 * 证据：UserInvoiceResendEmailService.resendInvoiceEmail —— data 恒 1 键 message
 * （i18n orders.order.invoice_resend_success，缺省「发票已重新发送到您的邮箱」）。
 * 副作用：confirm_email≠行 email 时（@Transactional）UPDATE order_invoice.email/update_time +
 * INSERT order_invoice_log（更新发票邮箱，operator_type=admin/operator_id=1）；
 * SendInvoiceEmailJob dispatch（confirm_email+invoice_file_url+company_id；**发布失败仅记日志，仍返回成功**）。
 */
@Schema(name = "OrdersFrontInvoiceResendSuccessEnvelope")
public class OrdersFrontInvoiceResendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重发结果（恒 1 键）")
	public OrdersFrontInvoiceResendDataDoc data;

	@Schema(name = "OrdersFrontInvoiceResendData")
	public static class OrdersFrontInvoiceResendDataDoc {

		@Schema(
				description = "提示文案（i18n orders.order.invoice_resend_success；缺省 发票已重新发送到您的邮箱）",
				example = "发票已重新发送到您的邮箱")
		public String message;
	}
}