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

package cn.shopex.ecshopx.payment.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付宝结果页参数失败信封（**HTTP 仍 200**，payment front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（AlipayH5SyncReturnService / AlipayAsyncNotifyVerificationService / AlipayOpenapiTradeQueryService /
 * AlipayPaymentConfigValidationService / AlipayNotifyOrderSidePortImpl）：
 * 缺少 out_trade_no；支付宝信息未配置，请联系商家；支付宝通知参数无效 / 支付宝通知缺少签名字段 / 支付宝公钥未配置 /
 * 支付宝异步通知验签失败；支付宝查单失败（或支付宝 sub_msg 原文）；回传参数无法解码 / 回传参数格式错误；
 * 储值单企业与回调企业不一致 / 订单企业与回调企业不一致 / 企业编号格式错误；订单不存在或主键无效 / 订单企业编号无效。
 * **嵌入 422**：店铺/平台支付宝配置不完整（ResourceException，见 BizFail 信封）。
 */
@Schema(
		name = "PaymentFrontAlipayResultParam400Envelope",
		description = "支付宝结果页参数失败信封（HTTP 200，data.status_code=400）")
public class PaymentFrontAlipayResultParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public PaymentFrontAlipayResultParam400DataDoc data;

	@Schema(name = "PaymentFrontAlipayResultParam400Data")
	public static class PaymentFrontAlipayResultParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "支付宝异步通知验签失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}