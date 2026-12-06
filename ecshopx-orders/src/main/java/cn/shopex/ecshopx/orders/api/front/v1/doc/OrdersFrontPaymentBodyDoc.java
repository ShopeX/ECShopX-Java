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
 * 仅 OpenAPI 文档；H5 发起支付请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappPaymentController.payment → WxappPaymentService.payment:407-533 / buildPaymentData:626-694 +
 * CZ 充值分支 DepositTradeWxappPaymentService.depositPayment。
 * 读取 12 用户键（见字段）。company_id 三级回退（claims → H5_COMPANY_ID 属性 → **merged.company_id**），
 * 全缺 → 真实 401；user_id 缺省 0（**不强制登录**，deposit 通道需 claims.user_card_code、alipaymini 需 claims.alipay_user_id）。
 * order_id 前两位大写 CZ → 充值分支（deposit_trade 表）；否则订单分支。
 * pay_type 缺省 wxpayh5（auth_code 有效时按条码前缀强制 wxpaypos/alipaypos）；adapay 需 pay_channel。
 */
@Schema(
		name = "OrdersFrontPaymentBody",
		description = "发起支付入参（order_id 必填；pay_type 与 auth_code 至少其一；adapay 加 pay_channel；query/body 等价合并，body 优先）")
public class OrdersFrontPaymentBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；null/空白/\"0\"/0 → 嵌入 400 订单号不存在；订单分支非 Long → 400 订单号不存在；"
					+ "**前两位大写 CZ → 充值分支**（deposit_trade_id，查无 → 422 添加失败））",
			example = "202612070001")
	public Object order_id;

	@Schema(
			description = "支付通道（与 auth_code **至少其一**；都缺 → 嵌入 400 支付方式必填；缺省 wxpayh5，lowercase；"
					+ "支持 wxpay 系/alipay 系/adapay/bspay/offline_pay/paypal/doumen_intl/point/deposit 等；"
					+ "total_fee=0 且 point>0 强制 point；CZ 分支仅 wxpay 系，其余 → 400 无此类型支付！）",
			example = "wxpayjs")
	public Object pay_type;

	@Schema(
			description = "付款码（可选；非空白非 \"0\" 即有效：^1[0-5]\\d{16}$ → wxpaypos；^(25-30)\\d{14,22}$ → alipaypos；"
					+ "有效时覆盖 pay_type 并回显 auth_code）",
			example = "134567890123456789")
	public Object auth_code;

	@Schema(
			description = "支付渠道（adapay **必传**，缺失 → 400 adapay支付方式 pay_channel必传；"
					+ "bspay/offline_pay/paypal/doumen_intl 透传；其余通道置空；非空白非 \"0\" 时回写订单 pay_channel）",
			example = "wx_lite")
	public Object pay_channel;

	@Schema(description = "微信 open_id 回退（可选；claims.open_id 空白时读取）", example = "oX1234567890")
	public Object open_id;

	@Schema(description = "支付完成回跳地址（可选；透传 return_url）", example = "https://m.example.com/pay/result")
	public Object return_url;

	@Schema(description = "来源标记（可选；透传 source）", example = "h5")
	public Object source;

	@Schema(description = "客户端 IP（可选；空白回退 spbill_create_ip）", example = "1.2.3.4")
	public Object client_ip;

	@Schema(description = "客户端 IP 回退键（可选；client_ip 空白时读取）", example = "1.2.3.4")
	public Object spbill_create_ip;

	@Schema(description = "支付备注（可选；透传 remark）", example = "")
	public Object remark;

	@Schema(description = "充值商品描述（可选；**仅 CZ 分支**：deposit_trade.detail 空白时回退）", example = "余额充值")
	public Object detail;

	@Schema(
			description = "公司 ID 回退（可选；仅 claims 与 H5_COMPANY_ID 属性全缺时读取；正 Long；全缺 → 真实 401）",
			example = "38")
	public Object company_id;
}