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
 * 仅 OpenAPI 文档；支付宝结果页业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（AlipayPaymentConfigValidationService.assertAsyncNotifyConfigComplete）：
 * 店铺支付宝配置不完整，请先完成配置后再切换收款主体（distributor 收款主体）；
 * 平台支付宝配置不完整，请先完成配置后再切换收款主体（平台主体）。
 * **嵌入 400**：out_trade_no/验签/查单/企业比对系列（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "PaymentFrontAlipayResultBizFailEnvelope",
		description = "支付宝结果页业务失败信封（HTTP 200，data.status_code=422）")
public class PaymentFrontAlipayResultBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PaymentFrontAlipayResultBizFailDataDoc data;

	@Schema(name = "PaymentFrontAlipayResultBizFailData")
	public static class PaymentFrontAlipayResultBizFailDataDoc {

		@Schema(description = "错误文案（店铺/平台支付宝配置不完整两条）", example = "平台支付宝配置不完整，请先完成配置后再切换收款主体")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}