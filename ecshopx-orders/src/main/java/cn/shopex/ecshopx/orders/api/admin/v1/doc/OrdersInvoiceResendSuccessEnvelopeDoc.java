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
 * 仅 OpenAPI 文档；重发发票邮件成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * InvoiceController.resendInvoice:589）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用：异步分发发票邮件任务（SendInvoiceEmailJobDispatchPublisher.publish，收件邮箱/发票文件 URL/company_id/
 * 固定主题「您的电子发票已生成」；**publish 异常吞掉仅记日志，仍返回成功**，InvoiceResendEmailService:97-102）；
 * 无 DB 写；@ShopLog 非 GET 操作员日志。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceResendSuccessEnvelope")
public class OrdersInvoiceResendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重发结果（恒 1 键）")
	public OrdersInvoiceResendDataDoc data;

	@Schema(name = "OrdersInvoiceResendData")
	public static class OrdersInvoiceResendDataDoc {

		@Schema(description = "固定布尔 true（邮件任务分发异常吞掉仍返回 true）", example = "true")
		public Boolean status;
	}
}