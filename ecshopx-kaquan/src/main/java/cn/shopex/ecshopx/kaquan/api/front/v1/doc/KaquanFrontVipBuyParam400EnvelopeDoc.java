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
 * 仅 OpenAPI 文档；H5 会员卡购买支付通道失败包装信封（**HTTP 仍 200**，类级 DINGO_400 → 嵌入 400，无 code/errors 键）。
 * 证据（VipGradeController + PaymentOrchestrator + 各 PaymentService）固定文案：
 * 「{pay_type}请选择支付渠道」（adapay/bspay 缺 pay_channel）；「请在支付宝小程序授权登录」（alipaymini 无 claims.alipay_user_id）；
 * 「不支持该支付方式」/「不支持该支付方式：{pay_type}」（wxpaypc/alipay/point/deposit 等 17 种显式拒绝 + 未知值）；
 * 「不支持支付服务，请联系商家」（wxpay 配置关闭/无 notify_url）；「创建交易单失败，请检查参数」（wxpay 无 open_id）；
 * 「支付失败」或微信统单 err 原文（wxpay 统单/签名失败）；adapay/bspay/alipaymini 渠道 SDK 异常文案透传。
 */
@Schema(
		name = "KaquanFrontVipBuyParam400Envelope",
		description = "支付通道失败包装信封（HTTP 200，data.status_code=400）")
public class KaquanFrontVipBuyParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontVipBuyParam400DataDoc data;

	@Schema(name = "KaquanFrontVipBuyParam400Data")
	public static class KaquanFrontVipBuyParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "不支持该支付方式：alipay")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}