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
 * 仅 OpenAPI 文档；H5 支付配置参数失败信封（**HTTP 仍 200**，payment front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一可证文案（FrontPaymentSettingReadService.getPaymentSetting）：暂时不支持 {pay_type}
 * （pay_type≠offline_pay，含缺失空串 → 「暂时不支持 」）。
 */
@Schema(
		name = "PaymentFrontGetSettingParam400Envelope",
		description = "支付配置参数失败信封（HTTP 200，data.status_code=400）")
public class PaymentFrontGetSettingParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public PaymentFrontGetSettingParam400DataDoc data;

	@Schema(name = "PaymentFrontGetSettingParam400Data")
	public static class PaymentFrontGetSettingParam400DataDoc {

		@Schema(description = "错误文案，格式 暂时不支持 {pay_type}", example = "暂时不支持 wxpay")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}