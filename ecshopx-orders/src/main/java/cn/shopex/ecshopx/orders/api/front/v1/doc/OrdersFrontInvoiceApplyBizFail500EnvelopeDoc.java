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
 * 仅 OpenAPI 文档；H5 申请发票嵌入 500 失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException(msg, embeddedStatusCode=500) → {"data":{message,status_code:500}}，无 code/msg 键）。
 * 唯一来源（UserInvoiceCreateService.getOrderInfo，仅**单订单模式**）：订单号为{order_id}的订单不存在 ——
 * order_id 非 Long / normal_orders 查无（company_id+order_id）/ order.user_id≠claims.user_id（非本人）。
 * 多订单模式同文案走默认嵌入 422（tx 内 ResourceException 无嵌入码）。
 */
@Schema(
		name = "OrdersFrontInvoiceApplyBizFail500Envelope",
		description = "申请发票嵌入 500 失败信封（HTTP 200，data.status_code=500，单订单模式订单不存在/非本人）")
public class OrdersFrontInvoiceApplyBizFail500EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontInvoiceApplyBizFail500DataDoc data;

	@Schema(name = "OrdersFrontInvoiceApplyBizFail500Data")
	public static class OrdersFrontInvoiceApplyBizFail500DataDoc {

		@Schema(description = "错误文案，固定格式 订单号为{order_id}的订单不存在", example = "订单号为202612070001的订单不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 500（HTTP 仍为 200）", example = "500")
		public Integer status_code;
	}
}