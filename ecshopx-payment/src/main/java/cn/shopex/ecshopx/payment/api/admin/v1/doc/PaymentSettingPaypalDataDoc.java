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
 * 仅 OpenAPI 文档；支付配置 paypal 分支 data（PaymentSettingReadService:156-169）。
 * 固定键证据 PaypalPaymentSettingWriter（5 键）。**店铺配置为空且 distributor_id>0 → 回退平台配置**。
 * 未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingPaypalData")
public class PaymentSettingPaypalDataDoc {

	@Schema(description = "PayPal client_id", example = "")
	public Object client_id;

	@Schema(description = "PayPal client_secret（原样透出）", example = "")
	public Object client_secret;

	@Schema(description = "沙箱模式（存储原样）", example = "")
	public Object sandbox;

	@Schema(description = "Webhook ID", example = "")
	public Object webhook_id;

	@Schema(description = "是否开启（存储原样）", example = "true")
	public Object is_open;

}
