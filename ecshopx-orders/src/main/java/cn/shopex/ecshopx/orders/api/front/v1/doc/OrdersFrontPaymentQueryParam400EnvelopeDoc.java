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
 * 仅 OpenAPI 文档；H5 支付结果查询参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（WxappPaymentController.query / OrdersPaymentTradeQueryService / OrdersPaymentChannelQueryService）：
 * 支付单不存在（trade_id 缺失/falsy/trade 查无）；支付失败（通道未识别/company_id、distributor_id 非数字/渠道运行时异常兜底）。
 * **嵌入 422**：支付失败（微信/支付宝渠道返回失败，ResourceException，见 BizFail 信封）。
 */
@Schema(
		name = "OrdersFrontPaymentQueryParam400Envelope",
		description = "支付结果查询参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontPaymentQueryParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPaymentQueryParam400DataDoc data;

	@Schema(name = "OrdersFrontPaymentQueryParam400Data")
	public static class OrdersFrontPaymentQueryParam400DataDoc {

		@Schema(description = "错误文案（支付单不存在 / 支付失败）", example = "支付单不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}