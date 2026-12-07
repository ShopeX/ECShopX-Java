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

import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingOfflineDataDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 支付配置成功信封（标准 ApiResult，payment front PaymentController.getPaymentSetting）。
 * 证据：FrontPaymentSettingReadService.getPaymentSetting:79-96 —— **仅支持 pay_type=offline_pay**
 * （其余 → 嵌入 400 暂时不支持 {pay_type}）。
 * **data 双形态**：Redis offlinePaySetting（company+country_code 语言切片）非空对象 →
 * 5 键配置（pay_name/pay_tips/pay_desc/auto_cancel_time/is_open，复用后台 PaymentSettingOfflineData；
 * pay_name 可被语言覆盖 Redis 键覆写）；未配置/解析为空 → **[] 空数组**（见 Empty 信封）。
 * 副作用：无（只读 Redis）。
 */
@Schema(name = "PaymentFrontGetSettingSuccessEnvelope")
public class PaymentFrontGetSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "offline_pay 配置（5 键；pay_name 语言覆盖）")
	public PaymentSettingOfflineDataDoc data;

	/** 未配置空数组形态。 */
	@Schema(name = "PaymentFrontGetSettingEmptyEnvelope", description = "支付配置未配置信封（data 恒 []）")
	public static class PaymentFrontGetSettingEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "恒 [] 空数组", oneOf = {PaymentFrontGetSettingEmptyArrayDoc.class})
		public Object data;
	}

	@Schema(name = "PaymentFrontGetSettingEmptyArray", description = "**恒 []**（未配置/解析为空，非对象）")
	public static class PaymentFrontGetSettingEmptyArrayDoc extends java.util.ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}