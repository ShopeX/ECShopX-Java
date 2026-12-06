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
 * 仅 OpenAPI 文档；H5 发票申请详情业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（front UserInvoiceController.readAuthIds / OrderInvoiceDetailService.getInvoiceDetail）：
 * 参数错误（claims company_id/user_id 缺失或非数字）；
 * OrdersBundle/Order.invoice_not_found（path id 空白/非 Long/发票查无 id+company_id；i18n 键文案原样透出）；
 * OrdersBundle/Order.order_not_found（发票行 order_id 空白/非 Long/订单 bundle 构建失败/orderInfo 缺失）。
 * 注意：本接口按 id+company_id 查询，**不校验发票 user_id 归属**（同租户他人发票亦可见，代码现状）。
 */
@Schema(
		name = "OrdersFrontInvoiceDetailBizFailEnvelope",
		description = "发票申请详情业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontInvoiceDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontInvoiceDetailBizFailDataDoc data;

	@Schema(name = "OrdersFrontInvoiceDetailBizFailData")
	public static class OrdersFrontInvoiceDetailBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 3 条）", example = "OrdersBundle/Order.invoice_not_found")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}