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
 * 仅 OpenAPI 文档；H5 发起支付参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（WxappPaymentService / DepositTradeWxappPaymentService / DepositWxpayRechargeUnifyService / OrdersPaymentDoPaymentService）：
 * 订单号不存在（order_id null/空白/"0"/0/非 Long）；支付方式必填（pay_type 与 auth_code 都缺）；
 * adapay支付方式 pay_channel必传；当前订单不需要支付（assoc 查无/状态非 NOTPAY、PART_PAYMENT；CZ trade_status≠NOTPAY）；
 * 暂不支持该订单类型的支付（supplier_order）；无此类型订单！（effective 不在支付支持族）；当前订单不存在（bundle 失败/CZ company 不符/money 非法）；
 * 请先登录（deposit 无 user_card_code）；请在支付宝小程序授权登录（alipaymini 无 alipay_user_id）；
 * 无此类型支付（doPayment 通道未识别）/无此类型支付！（CZ 非 wxpay 系）；不支持支付服务，请联系商家（CZ 微信配置缺失）；
 * 支付失败（CZ 统一下单失败，或微信 return_msg 原文）；支付单不存在/更新已处理，不需要更新/交易单状态更新失败（doPayment 部分路径）。
 * **嵌入 422**：处方/积分/交易单等 ResourceException 系列（见 BizFail 信封）。
 */
@Schema(
		name = "OrdersFrontPaymentParam400Envelope",
		description = "发起支付参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontPaymentParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPaymentParam400DataDoc data;

	@Schema(name = "OrdersFrontPaymentParam400Data")
	public static class OrdersFrontPaymentParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "支付方式必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}