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
 * 仅 OpenAPI 文档；H5 发起支付 CZ 充值分支成功信封（order_id 前两位大写 CZ）。
 * 证据：DepositTradeWxappPaymentService.depositPayment → DepositWxpayRechargeUnifyService.unifyAndBuildClientPayParams ——
 * 仅 wxpay 系通道；data=统一下单客户端参数 + trade_info（**2 键 {order_id,trade_id}，均为 deposit_trade_id，无 trade_source_type**）
 * + **order_type="recharge"**（恒定追加）。
 * 三种通道形态：wxpayh5(MWEB) → {mweb_url,trade_info,order_type}；wxpaypc(NATIVE) → {code_url,trade_info,order_type}；
 * 其余 wxpay(JSAPI) → {appId,timeStamp,nonceStr,package=prepay_id=…,signType=MD5,paySign,trade_info,order_type}。
 * 副作用：微信统一下单（第三方）+ deposit_trade 回写（unify 服务内）；无订单表写入。
 */
@Schema(name = "OrdersFrontPaymentRechargeEnvelope")
public class OrdersFrontPaymentRechargeEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "充值支付参数（通道三形态并集 + trade_info 2 键 + order_type=recharge）")
	public OrdersFrontPaymentRechargeDataDoc data;

	@Schema(name = "OrdersFrontPaymentRechargeData")
	public static class OrdersFrontPaymentRechargeDataDoc {

		@Schema(description = "恒 recharge", example = "recharge")
		public String order_type;

		@Schema(description = "交易标识（**2 键**，均为 deposit_trade_id）")
		public OrdersFrontPaymentRechargeTradeInfoDoc trade_info;

		@Schema(description = "微信 H5 支付跳转链接（仅 wxpayh5/MWEB）", example = "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=…")
		public String mweb_url;

		@Schema(description = "微信扫码支付链接（仅 wxpaypc/NATIVE）", example = "weixin://wxpay/bizpayurl?pr=…")
		public String code_url;

		@Schema(description = "JSAPI appId（仅 JSAPI 形态）", example = "wx1234567890")
		public String appId;

		@Schema(description = "JSAPI 时间戳秒字符串（仅 JSAPI 形态）", example = "1765123200")
		public String timeStamp;

		@Schema(description = "JSAPI 随机串（仅 JSAPI 形态）", example = "5K8264ILTKCH16CQ2502SI8ZNMTM67VS")
		public String nonceStr;

		@Schema(description = "JSAPI 固定包 prepay_id=…（仅 JSAPI 形态）", example = "prepay_id=wx201410272009395522657a690389285100")
		@com.fasterxml.jackson.annotation.JsonProperty("package")
		public String packageName;

		@Schema(description = "JSAPI 签名类型（恒 MD5）", example = "MD5")
		public String signType;

		@Schema(description = "JSAPI 签名（仅 JSAPI 形态）", example = "C380BEC2BFD727A4B6845133519F3AD6")
		public String paySign;
	}

	@Schema(name = "OrdersFrontPaymentRechargeTradeInfo", description = "充值交易标识（恒 2 键）")
	public static class OrdersFrontPaymentRechargeTradeInfoDoc {

		@Schema(description = "deposit_trade_id", example = "CZ202612070001")
		public String order_id;

		@Schema(description = "deposit_trade_id（同 order_id）", example = "CZ202612070001")
		public String trade_id;
	}
}