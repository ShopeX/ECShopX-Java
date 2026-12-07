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

package cn.shopex.ecshopx.payment.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付宝结果页成功信封（标准 ApiResult，payment front PaymentController.alipayResult）。
 * 证据：AlipayH5SyncReturnService.alipayResult —— data 恒 1 键 status：
 * 支付宝查单 trade_status 归一（TRADE_SUCCESS/TRADE_FINISHED → "SUCCESS"；其余原样：
 * WAIT_BUYER_PAY/TRADE_CLOSED 等）。
 * **副作用（GET 有写）**：验签通过后按 passback attach 分流——depositRecharge → 储值充值回调；
 * 否则订单支付回调 applyTradePaymentAfterAlipay（trade 完结/后续 dispatch 管线，与异步通知共用）。
 */
@Schema(name = "PaymentFrontAlipayResultSuccessEnvelope")
public class PaymentFrontAlipayResultSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付结果（恒 1 键）")
	public PaymentFrontAlipayResultDataDoc data;

	@Schema(name = "PaymentFrontAlipayResultData")
	public static class PaymentFrontAlipayResultDataDoc {

		@Schema(
				description = "支付状态（TRADE_SUCCESS/TRADE_FINISHED 归一 SUCCESS；其余查单原样 WAIT_BUYER_PAY/TRADE_CLOSED 等）",
				example = "SUCCESS")
		public String status;
	}
}