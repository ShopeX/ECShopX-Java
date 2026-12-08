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

package cn.shopex.ecshopx.payment.api.open.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信支付 V2 异步通知请求体（**原始 XML**，由 request.getInputStream 自行解析）。
 *
 * <p>解析器取根元素（约定 {@code <xml>}）下的**全部一级子元素**为键值（文本 trim），
 * 因此微信侧新增字段会原样透传给下游；此处只列出**代码明确读取或参与验签**的字段。
 * **禁用 DOCTYPE**，解析失败 → 返回 FAIL/invalid notify（HTTP 200）。
 *
 * <p>验签：除 sign 外**所有非空字段**按字典序拼 `k=v&...&key={API 密钥}` 后 MD5 大写，
 * 与 sign 忽略大小写比较；因此**任何额外字段都参与签名**。
 *
 * <p>公司归属：先用 appid 查授权方公司，查不到再按 trade_type（APP 走 APP 支付键）查 Redis 映射，
 * 仍无 → FAIL「微信支付信息未配置，请联系商家」。
 */
@Schema(
		name = "PaymentWxpayNotifyBody",
		description = "微信支付 V2 通知 XML（一级子元素即字段；下列为代码读取/参与验签的字段）")
public class PaymentWxpayNotifyBodyDoc {

	@Schema(description = "公众号/小程序/应用 appid（**用于定位公司**）", example = "wx1234567890abcdef")
	public String appid;

	@Schema(description = "商户号（参与验签）", example = "1900000109")
	public String mch_id;

	@Schema(description = "随机字符串（参与验签）", example = "5K8264ILTKCH16CQ2502SI8ZNMTM67VS")
	public String nonce_str;

	@Schema(description = "签名（**不参与自身拼接**；MD5 大写，比较时忽略大小写）", example = "C380BEC2BFD727A4B6845133519F3AD6")
	public String sign;

	@Schema(description = "签名类型（参与验签；V2 默认 MD5）", example = "MD5")
	public String sign_type;

	@Schema(description = "业务结果（**SUCCESS（忽略大小写）→ 支付成功**；否则取 trade_state）", example = "SUCCESS")
	public String result_code;

	@Schema(description = "返回状态码（参与验签）", example = "SUCCESS")
	public String return_code;

	@Schema(
			description = "交易状态（result_code 非 SUCCESS 时作为下游状态；**为空则用 PAYERROR**）",
			example = "SUCCESS")
	public String trade_state;

	@Schema(description = "交易类型（**APP 时改用 APP 支付的公司映射键**）", example = "JSAPI")
	public String trade_type;

	@Schema(description = "商户订单号（**下游回调的主键**）", example = "20261208000123")
	public String out_trade_no;

	@Schema(description = "微信支付订单号（缺失时下游 options 补 null）", example = "4200001234202612080000000001")
	public String transaction_id;

	@Schema(description = "订单金额（分；缺失时下游 options 补 null）", example = "101")
	public String total_fee;

	@Schema(description = "付款银行（缺失时下游 options 补 null）", example = "CMB_CREDIT")
	public String bank_type;

	@Schema(
			description = "商家回传参数（**URL 编码的 query 串**；解析出 attach=depositRecharge 走预存款充值回调，"
					+ "pay_type 覆盖下游 options.pay_type）",
			example = "attach%3DdepositRecharge%26pay_type%3Dwxpay")
	public String attach;

	@Schema(description = "支付完成时间 yyyyMMddHHmmss（参与验签）", example = "20261208120000")
	public String time_end;

	@Schema(description = "用户标识（参与验签）", example = "oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
	public String openid;
}