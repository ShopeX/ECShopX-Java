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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员卡购买成功信封（标准 ApiResult，front VipGradeController.buyDataVipGrade）。
 * 证据：{@code VipGradeMembercardPaymentOrchestratorService.pay} 按 pay_type 分派四通道，控制器统一追加 pay_fee/total_fee（分）。
 * **data 多形态**：
 * ①wxpay JSAPI：appId/timeStamp/nonceStr/package（prepay_id=…）/signType=MD5/paySign + trade_info + pay_fee/total_fee；
 * ②0 元单（任意通道 pay_fee=0）：pay_status=true + trade_info + pay_fee/total_fee；
 * ③adapay/bspay/alipaymini：**渠道 SDK 支付参数透传**（键集由渠道 payment_params JSON 决定，运行时动态；
 * 证据 mergeTradeInfo=parsePaymentParams(payment_params)+trade_info；缓存命中复用既有交易单参数）+ trade_info + pay_fee/total_fee。
 * trade_info 恒 3 键：order_id（字符串）/trade_id/trade_source_type=membercard。
 */
@Schema(name = "KaquanFrontVipBuySuccessEnvelope")
public class KaquanFrontVipBuySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付参数（形态随 pay_type；已证固定键如下，渠道 SDK 动态键见 description）",
			oneOf = {WxpayJsapiDataDoc.class, ZeroFeeDataDoc.class})
	public Object data;

	@Schema(name = "KaquanFrontVipBuyWxpayJsapiData", description = "wxpay JSAPI 支付参数（9 键）")
	public static class WxpayJsapiDataDoc {

		@Schema(description = "小程序 appid（会话 wxapp_appid）", example = "wx1234567890abcdef")
		public String appId;

		@Schema(description = "时间戳（秒，字符串）", example = "1780848000")
		public String timeStamp;

		@Schema(description = "随机串", example = "abc123def456")
		public String nonceStr;

		@Schema(name = "package", description = "预支付包（prepay_id=…）", example = "prepay_id=wx20261206abc")
		public String package_;

		@Schema(description = "签名类型，固定 MD5", example = "MD5")
		public String signType;

		@Schema(description = "支付签名", example = "A1B2C3D4E5F6")
		public String paySign;

		@Schema(description = "交易信息（3 键）")
		public TradeInfoDoc trade_info;

		@Schema(description = "实付金额（分；控制器追加）", example = "990")
		public Integer pay_fee;

		@Schema(description = "订单金额（分；控制器追加）", example = "990")
		public Integer total_fee;
	}

	@Schema(name = "KaquanFrontVipBuyZeroFeeData", description = "0 元单形态（4 键；任意通道 pay_fee=0）")
	public static class ZeroFeeDataDoc {

		@Schema(description = "恒 true（0 元直接成功）", example = "true")
		public Boolean pay_status;

		@Schema(description = "交易信息（3 键）")
		public TradeInfoDoc trade_info;

		@Schema(description = "实付金额（分；恒 0）", example = "0")
		public Integer pay_fee;

		@Schema(description = "订单金额（分）", example = "0")
		public Integer total_fee;
	}

	@Schema(name = "KaquanFrontVipBuyTradeInfo", description = "交易信息 3 键")
	public static class TradeInfoDoc {

		@Schema(description = "订单号（字符串）", example = "261206001000010101")
		public String order_id;

		@Schema(description = "交易单号", example = "T2612060001")
		public String trade_id;

		@Schema(description = "交易来源，固定 membercard", example = "membercard")
		public String trade_source_type;
	}
}