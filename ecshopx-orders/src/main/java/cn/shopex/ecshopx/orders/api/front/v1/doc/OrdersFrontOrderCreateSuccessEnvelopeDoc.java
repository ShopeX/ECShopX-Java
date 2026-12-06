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
 * 仅 OpenAPI 文档；H5 创建订单支付成功信封（标准 ApiResult，front WxappOrderController.createOrder）。
 * 证据链：WxappOrderCreateService.createOrder → registry.create（**落库**：orders/normal_orders_items/trade INSERT、
 * 库存/积分/预充点扣减、拼团/员工购扩展、疫情登记 INSERT）→ OrdersPaymentDoPaymentService.doPayment
 * （TX1 建 NOTPAY trade / 本地支付完结；TX2 持久化通道参数）→ payResult 追加 team_id/order_created。
 * data=支付通道拉起参数（**形态随 pay_type**，与 admin OrdersPaymentData 通道键同源但**无 order_id/order_info/auth_code 覆写键**）
 * + 恒追加 trade_info{order_id,trade_id,trade_source_type}/team_id/order_created。
 * 通道形态（互斥）：
 * ① 本地完结（point/prepaid_point/deposit/零元 localPay）pay_status=true；pos 另加 money 分字符串；
 * ② wxpayh5 → mweb_url；wxpaypc → code_url；wxpayapp → appid/partnerid/prepayid/package=Sign=WXPay/noncestr/timestamp/sign；
 * wxpay/wxpayjs/hfpay → appId/timeStamp/nonceStr/package=prepay_id=…/signType/paySign（JSAPI 6 键）；
 * ③ alipay/alipayh5 → payment 表单 HTML；alipaymini/其他 alipay → orderString；
 * ④ offline_pay/paypal → pay_type/trade_id；doumen_intl → pay_type/pay_url/trade_id/transaction_id；
 * ⑤ bspay/adapay → 通道 SDK 参数（wx_lite/wx_pub/wx_qr pay_info JSON 解码 Map〔JSAPI 键；解码失败 → {pay_info:原串}〕；
 * alipay/alipay_wap → {payment}；alipay_qr → {payment,qrcode_url}〔bspay〕/{payment}〔adapay〕）；
 * 命中已缓存 payment_params 的 trade → 原样回放缓存 JSON。
 * 注：wxpaypos/alipaypos 本端点 data 不透传 auth_code → 恒嵌入 400 缺少付款码（付款码支付走 /wxapp/payment）。
 * 副作用：**创建订单全链写库 + 第三方支付调用**（微信 V2/支付宝 SDK/Adapay/BSPay/汇付/抖盟）、流程日志/支付提醒异步 dispatch。
 */
@Schema(name = "OrdersFrontOrderCreateSuccessEnvelope")
public class OrdersFrontOrderCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付拉起参数（形态随 pay_type，键位并集见字段说明）")
	public OrdersFrontOrderCreatePayDataDoc data;

	@Schema(name = "OrdersFrontOrderCreatePayData",
			description = "支付通道参数并集（恒 3 追加键 trade_info/team_id/order_created + 通道互斥条件键；无 admin 端 order_id/order_info/auth_code）")
	public static class OrdersFrontOrderCreatePayDataDoc {

		@Schema(description = "交易标识（恒 3 键）")
		public OrdersFrontOrderCreateTradeInfoDoc trade_info;

		@Schema(description = "拼团团 ID（**恒在**；非拼团单 null）", example = "null")
		public Object team_id;

		@Schema(description = "订单创建时间（**恒在**；Unix 秒 Int=create_time；membercard 为 created）", example = "1765123200")
		public Object order_created;

		@Schema(description = "支付完成标记（本地完结 point/prepaid_point/deposit/pos/零元单 true；拉起参数形态无此键）", example = "true")
		public Boolean pay_status;

		@Schema(description = "收款金额（分字符串；**仅 pos 本地完结**）", example = "9900")
		public String money;

		@Schema(description = "渠道交易号（**仅 doumen_intl**；本端点条码通道不可达）", example = "4200001234202612070001")
		public String transaction_id;

		@Schema(description = "支付类型回显（**仅 offline_pay/paypal/doumen_intl**）", example = "offline_pay")
		public String pay_type;

		@Schema(description = "微信 H5 支付跳转链接（**仅 wxpayh5 MWEB**）", example = "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=…")
		public String mweb_url;

		@Schema(description = "微信扫码支付链接（**仅 wxpaypc NATIVE**）", example = "weixin://wxpay/bizpayurl?pr=…")
		public String code_url;

		@Schema(description = "微信 APP appid（**仅 wxpayapp**）", example = "wx1234567890")
		public String appid;

		@Schema(description = "微信 APP 商户号（**仅 wxpayapp**）", example = "1900000109")
		public String partnerid;

		@Schema(description = "微信 APP 预支付 ID（**仅 wxpayapp**）", example = "wx202612070001")
		public String prepayid;

		@Schema(description = "微信包（wxpayapp 恒 Sign=WXPay；wxpay/wxpayjs/hfpay/通道 pay_info=prepay_id=…）", example = "prepay_id=wx202612070001")
		@com.fasterxml.jackson.annotation.JsonProperty("package")
		public String packageName;

		@Schema(description = "微信 APP 随机串（**仅 wxpayapp**）", example = "5K8264ILTKCH16CQ2502SI8ZNMTM67VS")
		public String noncestr;

		@Schema(description = "微信 APP 时间戳秒字符串（**仅 wxpayapp**）", example = "1765123200")
		public String timestamp;

		@Schema(description = "微信 APP 签名 MD5（**仅 wxpayapp**）", example = "C380BEC2BFD727A4B6845133519F3AD6")
		public String sign;

		@Schema(description = "JSAPI appId（**wxpay/wxpayjs/hfpay** 及 bspay/adapay wx_lite/wx_pub pay_info 解码）", example = "wx1234567890")
		public String appId;

		@Schema(description = "JSAPI 时间戳秒字符串（同上）", example = "1765123200")
		public String timeStamp;

		@Schema(description = "JSAPI 随机串（同上）", example = "5K8264ILTKCH16CQ2502SI8ZNMTM67VS")
		public String nonceStr;

		@Schema(description = "JSAPI 签名类型（wxpay/wxpayjs 恒 MD5；hfpay/通道按返回）", example = "MD5")
		public String signType;

		@Schema(description = "JSAPI 支付签名（同上）", example = "C380BEC2BFD727A4B6845133519F3AD6")
		public String paySign;

		@Schema(description = "支付宝表单 HTML（**alipay PC / alipayh5 WAP**）或通道二维码串（bspay/adapay alipay/alipay_wap/alipay_qr）", example = "<form name=\"punchout_form\" …>")
		public String payment;

		@Schema(description = "支付宝 SDK 订单串（**alipaymini/其他 alipay APP 形态**）", example = "app_id=…&biz_content=…&sign=…")
		public String orderString;

		@Schema(description = "通道二维码链接（**仅 bspay alipay_qr**）", example = "https://qr.alipay.com/…")
		public String qrcode_url;

		@Schema(description = "通道 pay_info 原串（bspay/adapay pay_info JSON 解码失败兜底键）", example = "{\"appId\":\"wx…\"}")
		public String pay_info;

		@Schema(description = "交易单号（**仅 offline_pay/paypal/doumen_intl** 顶层回显）", example = "T202612070001")
		public String trade_id;

		@Schema(description = "抖盟国际收银台链接（**仅 doumen_intl**）", example = "https://checkout.example.com/…")
		public String pay_url;
	}

	@Schema(name = "OrdersFrontOrderCreateTradeInfo", description = "交易标识（恒 3 键）")
	public static class OrdersFrontOrderCreateTradeInfoDoc {

		@Schema(description = "订单 ID（字符串）", example = "202612070001")
		public String order_id;

		@Schema(description = "交易单号（trade_id）", example = "T202612070001")
		public String trade_id;

		@Schema(description = "交易来源类型（=order_type slug；空回退 normal）", example = "normal")
		public String trade_source_type;
	}
}