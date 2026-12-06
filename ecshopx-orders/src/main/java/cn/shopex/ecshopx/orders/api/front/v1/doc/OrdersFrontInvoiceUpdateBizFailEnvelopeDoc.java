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
 * 仅 OpenAPI 文档；H5 更新发票申请业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（front UserInvoiceController.readAuthIds / OrderInvoiceUpdateService）：
 * 参数错误（claims company_id/user_id 缺失或非数字）；
 * 发票已取消（取消分支行状态已 cancel）；发票当前状态不能取消（取消分支行状态非 pending/fail）；
 * 发票信息更新失败：{发票ID必填；发票类型必填；发票类型不正确；抬头必填}（常规分支校验，「；」拼接多条）；
 * OrdersBundle/Order.invoice_not_found（invoice_id 空白/非 Long/查无〔本人限定〕，i18n 键文案）；
 * 订单号为{首段}的订单不存在（发票 order_id 首段非 Long/订单查无）；订单已取消，无法修改发票信息（CANCEL 含 NOTPAY 合成取消）；
 * 参数类型错误（数字列非数字）；未查询到更新数据（发票 UPDATE 0 行）；订单不存在（订单 UPDATE 0 行）；记录发票日志失败（日志 JSON 序列化异常）。
 */
@Schema(
		name = "OrdersFrontInvoiceUpdateBizFailEnvelope",
		description = "更新发票申请业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontInvoiceUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontInvoiceUpdateBizFailDataDoc data;

	@Schema(name = "OrdersFrontInvoiceUpdateBizFailData")
	public static class OrdersFrontInvoiceUpdateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 11 条）", example = "发票当前状态不能取消")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}