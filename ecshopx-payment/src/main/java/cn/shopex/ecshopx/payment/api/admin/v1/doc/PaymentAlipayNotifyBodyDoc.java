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

package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付宝异步通知请求（application/x-www-form-urlencoded，支付宝服务器 POST；
 * PaymentNotifyController.handle → AlipayNotifyFacade.handle → AlipayNotifyPaymentContextLoader.load）。
 * **无 passback_params 键 → 直接 200 {"data":[]}（不做任何处理）**。
 * charset 缺省 gb2312（值按 ISO-8859-1 字节转码到该字符集再 UTF-8 化；非法字符集名回退 GB2312）。
 * passback_params：URL 解码（失败 → 嵌入 400「回传参数无法解码」）→ query-string 解析（失败 → 400「回传参数格式错误」）；
 * 其中 company_id 必填（缺失 → 400「缺少企业编号」；非数字 → 400「企业编号格式错误」）、
 * attach="depositRecharge" 走储值分支、pay_type 透传支付回调 options。
 * out_trade_no：订单/储值单号（查无 → 400「订单不存在或主键无效」/「储值单不存在或主键无效」；
 * 单据企业与 passback company_id 不一致 → 400「订单/储值单企业与回调企业不一致」）。
 * trade_status：TRADE_SUCCESS/TRADE_FINISHED → SUCCESS，其他原样透传回调。trade_no → options.transaction_id。
 * sign 必填（缺失 → 验签阶段 400「支付宝通知缺少签名字段」）；sign_type 缺省 RSA2；其余支付宝标准字段参与验签。
 */
@Schema(name = "PaymentAlipayNotifyBody")
public class PaymentAlipayNotifyBodyDoc {

	@Schema(description = "回传参数（**键必须存在**否则 200 {data:[]} 忽略；URL 编码 query-string：company_id 必填、"
			+ "attach=depositRecharge 走储值、pay_type 透传；解码失败 → 嵌入 400）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "company_id%3D1%26pay_type%3Dalipay")
	public String passback_params;

	@Schema(description = "商户订单号/储值单号（查无/企业编号无效 → 嵌入 400；与 passback company_id 不一致 → 嵌入 400）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
	public String out_trade_no;

	@Schema(description = "支付宝交易号（透传 options.transaction_id）", example = "2023110122001400001")
	public String trade_no;

	@Schema(description = "交易状态（TRADE_SUCCESS/TRADE_FINISHED → SUCCESS；其他原样透传支付回调；缺失 → 空串）",
			example = "TRADE_SUCCESS")
	public String trade_status;

	@Schema(description = "签名（**验签必填**；缺失 → 嵌入 400「支付宝通知缺少签名字段」；验签失败 → 400「支付宝异步通知验签失败」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "BASE64_SIGNATURE")
	public String sign;

	@Schema(description = "签名算法（缺省 RSA2）", example = "RSA2")
	public String sign_type;

	@Schema(description = "编码（缺省 gb2312；值按 ISO-8859-1 字节转码；非法名回退 GB2312）", example = "utf-8")
	public String charset;

	@Schema(description = "支付宝应用 app_id（标准通知字段，参与验签）", example = "2021000000000000")
	public String app_id;
}