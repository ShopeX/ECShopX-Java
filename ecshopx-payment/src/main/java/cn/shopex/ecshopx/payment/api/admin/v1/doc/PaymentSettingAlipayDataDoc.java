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
 * 仅 OpenAPI 文档；支付配置 alipay 分支 data（PaymentSettingReadService:103-108）。
 * 固定键证据 AlipayPaymentSettingWriter.write:49-67（恒 4 键整体覆盖写入）。未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingAlipayData")
public class PaymentSettingAlipayDataDoc {

	@Schema(description = "支付宝应用 app_id", example = "2021000000000000")
	public String app_id;

	@Schema(description = "应用私钥（原样透出不脱敏）", example = "MIIEvQIBADANBgkq...")
	public String private_key;

	@Schema(description = "支付宝公钥（原样透出）", example = "MIIBIjANBgkq...")
	public String ali_public_key;

	@Schema(description = "是否开启（保存端 strictTrueString 归一为字符串 \"true\"/\"false\"）", example = "true")
	public String is_open;

}
