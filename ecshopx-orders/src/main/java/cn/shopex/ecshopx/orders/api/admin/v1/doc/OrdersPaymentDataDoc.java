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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；下单支付 data（**多形态并集**，NormalOrderAdminPaymentService.payment:174-182 →
 * OrdersPaymentDoPaymentService.doPayment:142-211）。控制器恒覆写/追加 4 键：pay_type（最终通道，含条码/积分强制）、
 * order_id（**字符串** canonical）、team_id（orderInfo 无此键 → **恒 null**）、order_info（153 键订单树，
 * 与 OrdersFapiaolistOrderInfo 同源，pay_type 覆写为最终通道）；auth_code 有效时另追加 auth_code 回显。
 * 通道形态（互斥，字段按通道出现）：
 * ① 本地完结（point/prepaid_point/deposit/零元 localPay）：pay_status=true + trade_info；pos 另加 money（字符串分）。
 * ② wxpaypos 条码成功：pay_status=true + transaction_id + trade_info。
 * ③ alipaypos：10000 → pay_status=true/status=SUCCESS/msg=支付成功/pay_type=alipaypos/transaction_id 条件；
 * 10003 → pay_status=false/status=USERPAYING/msg（subMsg 优先，缺省「支付处理中」）。
 * ④ wxpayh5 → mweb_url；wxpaypc → code_url；wxpayapp → appid/partnerid/prepayid/package=Sign=WXPay/noncestr/timestamp/sign；
 * wxpayjs/hfpay → appId/timeStamp/nonceStr/package=prepay_id=…/signType=MD5/paySign（微信 JSAPI 拉起参数）。
 * ⑤ alipay/alipayh5 → payment（表单 HTML）；alipaymini/其他 alipay → orderString（SDK 订单串）。
 * ⑥ offline_pay/paypal → pay_type/trade_id（+trade_info）。doumen_intl → pay_type/pay_url/trade_id/transaction_id。
 * ⑦ bspay/adapay → 通道 SDK 参数（wx_lite/wx_pub/wx_qr：pay_info JSON 解码 Map〔微信 JSAPI 键，解码失败 → {pay_info:原串}〕；
 * alipay_wap → {payment:qr}；alipay_qr → {payment,qrcode_url}〔bspay〕/{payment}〔adapay〕）；
 * 命中已缓存 payment_params 的 NOTPAY trade → 原样回放缓存 JSON（含当时通道键）。
 * trade_info 恒 3 键 {order_id,trade_id,trade_source_type}。延迟单已恢复/已支付路径 → 仅 pay_status/order_id/pay_type 3 键（无 order_info）。
 */
@Schema(name = "OrdersPaymentData", description = "下单支付结果（多通道形态并集；恒 4 键 + 通道条件键）")
public class OrdersPaymentDataDoc {

	// ── 控制器恒覆写/追加 4 键（payment:176-180）──

	@Schema(description = "最终支付通道（lowercase；条码/积分强制覆写后值）", example = "pos")
	public String pay_type;

	@Schema(description = "订单号（**字符串** canonical）", example = "202311010001")
	public String order_id;

	@Schema(description = "拼团 ID（orderInfo 无 team_id 键 → **恒 null**）", example = "null")
	public Object team_id;

	@Schema(description = "订单信息（153 键，字段见 OrdersFapiaolistOrderInfo 同源；pay_type 覆写为最终通道；延迟单已恢复路径无此键）")
	public OrdersFapiaolistOrderInfoDoc order_info;

	@Schema(description = "付款码回显（条件键：请求 auth_code 有效时）", example = "134567890123456789")
	public String auth_code;

	// ── 本地完结 / 条码形态 ──

	@Schema(description = "支付完成标记（本地完结/条码成功 true；alipaypos 10003 用户支付中 false；拉起参数形态无此键）", example = "true")
	public Boolean pay_status;

	@Schema(description = "交易标识（恒 3 键 order_id/trade_id/trade_source_type；本地完结与多数通道均附带）")
	public OrdersPaymentTradeInfoDoc trade_info;

	@Schema(description = "收款金额（**字符串**分；仅 pos 本地完结）", example = "9900")
	public String money;

	@Schema(description = "渠道交易号（wxpaypos 成功 / alipaypos 10000 条件 / doumen_intl）", example = "4200001234202311010001")
	public String transaction_id;

	@Schema(description = "alipaypos 状态：SUCCESS（10000）/ USERPAYING（10003）", example = "SUCCESS")
	public String status;

	@Schema(description = "alipaypos 文案：支付成功 / subMsg 优先 / 支付处理中", example = "支付成功")
	public String msg;

	// ── 微信拉起形态 ──

	@Schema(description = "微信 H5 支付跳转链接（wxpayh5 MWEB）", example = "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=…")
	public String mweb_url;

	@Schema(description = "微信扫码支付链接（wxpaypc NATIVE）", example = "weixin://wxpay/bizpayurl?pr=…")
	public String code_url;

	@Schema(description = "微信 APP 支付 appid（wxpayapp）", example = "wx1234567890")
	public String appid;

	@Schema(description = "微信 APP 支付商户号（wxpayapp）", example = "1900000109")
	public String partnerid;

	@Schema(description = "微信 APP 支付预支付 ID（wxpayapp）", example = "wx201410272009395522657a690389285100")
	public String prepayid;

	@Schema(description = "微信 APP 支付固定包 Sign=WXPay（wxpayapp）；JSAPI package=prepay_id=…（wxpayjs/hfpay/通道 pay_info）", example = "Sign=WXPay")
	@com.fasterxml.jackson.annotation.JsonProperty("package")
	public String packageName;

	@Schema(description = "微信 APP 支付随机串（wxpayapp）", example = "5K8264ILTKCH16CQ2502SI8ZNMTM67VS")
	public String noncestr;

	@Schema(description = "微信 APP 支付时间戳秒字符串（wxpayapp）", example = "1700000000")
	public String timestamp;

	@Schema(description = "微信 APP 支付签名 MD5（wxpayapp）", example = "C380BEC2BFD727A4B6845133519F3AD6")
	public String sign;

	@Schema(description = "JSAPI appId（wxpayjs/hfpay/bspay/adapay wx_lite/wx_pub pay_info 解码）", example = "wx1234567890")
	public String appId;

	@Schema(description = "JSAPI 时间戳（wxpayjs/hfpay/通道 pay_info）", example = "1700000000")
	public String timeStamp;

	@Schema(description = "JSAPI 随机串（wxpayjs/hfpay/通道 pay_info）", example = "5K8264ILTKCH16CQ2502SI8ZNMTM67VS")
	public String nonceStr;

	@Schema(description = "JSAPI 签名类型（wxpayjs 恒 MD5；hfpay/通道按返回）", example = "MD5")
	public String signType;

	@Schema(description = "JSAPI 支付签名（wxpayjs/hfpay/通道 pay_info）", example = "C380BEC2BFD727A4B6845133519F3AD6")
	public String paySign;

	// ── 支付宝 / 其他通道形态 ──

	@Schema(description = "支付宝表单 HTML（alipay PC / alipayh5 WAP）或通道二维码串（bspay/adapay alipay_wap/alipay_qr）", example = "<form name=\"punchout_form\" …>")
	public String payment;

	@Schema(description = "支付宝 SDK 订单串（alipaymini/其他 alipay APP 形态）", example = "app_id=…&biz_content=…&sign=…")
	public String orderString;

	@Schema(description = "通道二维码链接（bspay alipay_qr）", example = "https://qr.alipay.com/…")
	public String qrcode_url;

	@Schema(description = "通道 pay_info 原串（bspay/adapay pay_info JSON 解码失败时兜底键）", example = "{\"appId\":\"wx…\"}")
	public String pay_info;

	@Schema(description = "交易单号（offline_pay/paypal/doumen_intl 形态）", example = "1001")
	public String trade_id;

	@Schema(description = "斗门国际收银台链接（doumen_intl）", example = "https://checkout.example.com/…")
	public String pay_url;

	/** 交易标识。证据：OrdersPaymentDoPaymentService.buildTradeInfoMap:908-914 / OrdersExternalPayParamBuildService.attachTradeInfo:725-731。 */
	@Schema(name = "OrdersPaymentTradeInfo")
	public static class OrdersPaymentTradeInfoDoc {

		@Schema(description = "订单号（字符串）", example = "202311010001")
		public String order_id;

		@Schema(description = "交易单号（店铺 shop_code 前缀 + 数字 ID）", example = "1001")
		public String trade_id;

		@Schema(description = "交易来源类型（入参 order_type，缺省 normal）", example = "normal")
		public String trade_source_type;
	}
}