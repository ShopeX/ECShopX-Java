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
 * 仅 OpenAPI 文档；下单支付请求体（NormalOrderController.payment:467-476，merged=query/form+body，body 覆盖）。
 * 校验证据 NormalOrderAdminPaymentService.payment:71-183：order_id null/空白/\"0\"/0/非数字 → 422「订单号不存在」；
 * auth_code 与 pay_type **至少一个有效**（isBlankOrZeroLike：null/空白/\"0\"/0 无效；全无效 → 422「支付方式必填」）；
 * pay_type 有效值取 trim 原串（doPayment 内 lowercase），缺失但有 auth_code → 缺省 wxpayh5；
 * auth_code 有效时按条码前缀强制覆写：^1[0-5]\d{16}$ → wxpaypos、^(25|26|27|28|29|30)\d{14,22}$ → alipaypos；
 * total_fee=0 且 point>0 → 强制 point。pay_channel 仅 adapay/bspay/offline_pay/paypal 时透传（否则恒 ""）。
 * open_id：JWT open_id 优先，缺失取本键。延迟单（Redis 快照，assoc 查无）仅支持 pos/wxpaypos/alipaypos（否则 422「暂不支持该支付方式」）。
 */
@Schema(name = "OrdersPaymentBody")
public class OrdersPaymentBodyDoc {

	@Schema(description = "订单号（**必填**；null/空白/\"0\"/0/非数字 → 422「订单号不存在」）", example = "202311010001")
	public Object order_id;

	@Schema(
			description =
					"支付方式（与 auth_code 至少一个有效；缺失但有 auth_code → wxpayh5）。取值（doPayment lowercase）："
							+ "pos 现金 / point 积分 / prepaid_point 企业购预充点 / deposit 储值 / wxpayh5(MWEB) / wxpayjs(JSAPI) / wxpaypc(NATIVE) / "
							+ "wxpayapp(APP) / wxpaypos(付款码) / alipay(PC 表单) / alipayh5(WAP) / alipaymini(当面付) / alipaypos(条码) / "
							+ "adapay / bspay / hfpay / offline_pay / paypal / doumen_intl；其他 → 422「无此类型支付」",
			example = "pos")
	public Object pay_type;

	@Schema(
			description = "付款码/条码（与 pay_type 至少一个有效；有效时按前缀强制 wxpaypos/alipaypos；wxpaypos/alipaypos 通道缺失 → 422「缺少付款码」）",
			example = "134567890123456789")
	public Object auth_code;

	@Schema(description = "订单类型（trade_source_type；空白/\"0\"/0 → 缺省 normal）", example = "normal")
	public Object order_type;

	@Schema(description = "支付渠道（仅 adapay/bspay/offline_pay/paypal 生效：wx_lite/wx_pub/wx_qr/alipay/alipay_wap/alipay_qr 等；写入订单与 trade 匹配键）", example = "wx_lite")
	public Object pay_channel;

	@Schema(description = "会员 open_id（JWT open_id 优先；JSAPI/小程序通道需要）", example = "oABC123")
	public Object open_id;

	@Schema(description = "支付完成回跳地址（alipay PC/WAP 表单 return_url）", example = "https://m.example.com/paid")
	public Object return_url;

	@Schema(description = "来源标识（透传支付通道 source）", example = "shop")
	public Object source;

	@Schema(description = "客户端 IP（缺失取 spbill_create_ip；再缺省通道用 127.0.0.1）", example = "203.0.113.1")
	public Object client_ip;

	@Schema(description = "客户端 IP 别名（client_ip 缺失时使用）", example = "203.0.113.1")
	public Object spbill_create_ip;

	@Schema(description = "支付备注（透传通道 remark）", example = "门店收款")
	public Object remark;
}