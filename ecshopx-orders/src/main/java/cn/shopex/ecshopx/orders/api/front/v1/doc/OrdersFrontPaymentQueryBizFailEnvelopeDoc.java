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
 * 仅 OpenAPI 文档；H5 支付结果查询业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（OrdersPaymentChannelQueryService）：支付失败 ——
 * 微信 orderquery 请求异常/返回空白/return_code、result_code 非 SUCCESS/trade_state 非 SUCCESS、USERPAYING；
 * 支付宝查询失败；doumen transaction_id 缺失。
 * **嵌入 400**：支付单不存在/通道未识别等（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontPaymentQueryBizFailEnvelope",
		description = "支付结果查询业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontPaymentQueryBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPaymentQueryBizFailDataDoc data;

	@Schema(name = "OrdersFrontPaymentQueryBizFailData")
	public static class OrdersFrontPaymentQueryBizFailDataDoc {

		@Schema(description = "错误文案，固定 支付失败", example = "支付失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}