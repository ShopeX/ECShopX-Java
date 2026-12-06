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
 * 仅 OpenAPI 文档；H5 重发发票邮箱业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（front UserInvoiceController.readAuthIds / UserInvoiceResendEmailService，i18n 缺省简体中文兜底）：
 * 参数错误（claims company_id/user_id 缺失或非数字）；
 * 请输入电子邮箱（confirm_email 键缺失，orders.order.email_required）；
 * 邮箱格式不正确（trim 空白/InternetAddress 校验失败，orders.order.email_invalid_format）；
 * 重发发票失败（id 非 Long/查无〔本人限定〕/invoice_file_url 空白或 "0"，orders.order.invoice_resend_failed）；
 * 记录发票日志失败（邮箱变更日志 JSON 序列化异常）。
 * 注意：SendInvoiceEmailJob 发布失败仅记 error 日志，**不影响成功返回**。
 */
@Schema(
		name = "OrdersFrontInvoiceResendBizFailEnvelope",
		description = "重发发票邮箱业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontInvoiceResendBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontInvoiceResendBizFailDataDoc data;

	@Schema(name = "OrdersFrontInvoiceResendBizFailData")
	public static class OrdersFrontInvoiceResendBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 5 条）", example = "重发发票失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}