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
 * 仅 OpenAPI 文档；H5 订单详情参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}；存在 **embedded 500** 变体）。
 * 可证文案：订单号必填（path 空白/"0"）；参数错误（order_id 非 Long / postProcess items 非 List）；
 * 缺少 company_id（claims company 缺失/≤0）；支付单不存在（TD 前缀 trade 查无）；
 * **订单号为{order_id}的订单不存在**（normal 管道订单查无，embeddedStatusCode=500 → data.status_code=**500**，HTTP 仍 200）。
 */
@Schema(
		name = "OrdersFrontOrderDetailParam400Envelope",
		description = "订单详情参数失败信封（HTTP 200，data.status_code=400；订单不存在变体 500）")
public class OrdersFrontOrderDetailParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderDetailParam400DataDoc data;

	@Schema(name = "OrdersFrontOrderDetailParam400Data")
	public static class OrdersFrontOrderDetailParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举 5 条）", example = "订单号必填")
		public String message;

		@Schema(description = "嵌入状态码（400；「订单号为…的订单不存在」为 500；HTTP 均 200）", example = "400")
		public Integer status_code;
	}
}