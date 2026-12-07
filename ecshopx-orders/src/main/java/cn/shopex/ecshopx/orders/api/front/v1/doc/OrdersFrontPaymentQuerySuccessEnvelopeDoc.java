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
 * 仅 OpenAPI 文档；H5 支付结果查询成功信封（标准 ApiResult，front WxappPaymentController.query）。
 * 证据：OrdersPaymentTradeQueryService.resolve + OrdersPaymentChannelQueryService.query ——
 * **三种 data 形态**：
 * 1) trade 已 SUCCESS → 恒 2 键 {status:"SUCCESS",msg:"支付成功"}（**不查渠道、无 trade_id/pay_type**）；
 * 2) 渠道查询（wxpay 系微信 orderquery / alipay 系支付宝 trade.query / doumen_intl）→
 *    {status,msg,pay_type,trade_id} + 条件 transaction_id（SUCCESS 且渠道返回时）；
 *    wxpay USERPAYING → status=USERPAYING、msg=trade_state_desc 或「支付处理中」；
 *    offline_pay/paypal → 恒 {status:"FAIL",msg:"支付失败",pay_type,trade_id}；
 *    doumen_intl → {status,transaction_id,pay_type:"doumen_intl"} + 条件 msg；
 *    trade_id/pay_type 空白时以 trade 行回填。
 * 3) 其余通道 → 嵌入 400 支付失败。
 * **副作用**：渠道返回 SUCCESS 时 finalizeTradeSuccessAfterChannelQuery（trade 置 SUCCESS/交易完成后续处理，
 * 与支付回调同管线）；否则只读。
 */
@Schema(name = "OrdersFrontPaymentQuerySuccessEnvelope")
public class OrdersFrontPaymentQuerySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "查询结果（已 SUCCESS 2 键；渠道形态 4-5 键，见字段条件说明）")
	public OrdersFrontPaymentQueryDataDoc data;

	@Schema(name = "OrdersFrontPaymentQueryData")
	public static class OrdersFrontPaymentQueryDataDoc {

		@Schema(
				description = "支付状态：SUCCESS 成功 / USERPAYING 微信支付中 / FAIL offline_pay、paypal 恒失败；doumen 按渠道映射",
				allowableValues = {"SUCCESS", "USERPAYING", "FAIL"},
				example = "SUCCESS")
		public String status;

		@Schema(
				description = "状态文案（SUCCESS → trade_state_desc 或 支付成功；USERPAYING → desc 或 支付处理中；FAIL → 支付失败；doumen 条件）",
				example = "支付成功")
		public String msg;

		@Schema(description = "支付通道（**trade 已 SUCCESS 早退形态无此键**；渠道形态 trade 行值回填）", example = "wxpayjs")
		public String pay_type;

		@Schema(description = "支付单号（**早退形态无此键**；渠道形态 trade 行值回填）", example = "202612070001T1")
		public String trade_id;

		@Schema(description = "渠道交易号（条件键：SUCCESS 且渠道返回；doumen 恒有）", example = "4200001234202311010001")
		public String transaction_id;
	}
}