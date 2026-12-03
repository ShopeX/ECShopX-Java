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
 * 仅 OpenAPI 文档；支付配置 doumen_intl 分支 data（PaymentSettingReadService:170-172 →
 * DoumenIntlPaymentSettingReader.getMasked:44-53）。固定键证据 DoumenIntlPaymentSettingWriter（5 键）；
 * **X-SecretKey 脱敏覆写**（****+末4位）。未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingDoumenIntlData")
public class PaymentSettingDoumenIntlDataDoc {

	@Schema(description = "是否开启（存储原样）", example = "true")
	public Object is_open;

	@com.fasterxml.jackson.annotation.JsonProperty("X-AccessCode")
	@Schema(description = "接入编码", example = "")
	public Object X_AccessCode;

	@com.fasterxml.jackson.annotation.JsonProperty("X-SecretKey")
	@Schema(description = "密钥（**脱敏：****+末 4 位；长度≤4 → 恒 ****；空 → 空串**）", example = "****abcd")
	public String X_SecretKey;

	@Schema(description = "应用 ID", example = "")
	public Object appId;

	@Schema(description = "回跳地址", example = "")
	public Object return_url;

}
