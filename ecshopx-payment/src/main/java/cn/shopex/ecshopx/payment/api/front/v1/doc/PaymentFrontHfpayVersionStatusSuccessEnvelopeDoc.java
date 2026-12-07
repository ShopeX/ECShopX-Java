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
 * 仅 OpenAPI 文档；汇付状态成功信封（标准 ApiResult，payment front PaymentController.getHfpayVersionStatus）。
 * 证据：HfpayVersionStatusService.getHfpayVersionStatus —— data 恒 1 键 hfpay_version_status（布尔）：
 * 环境配置 ecshopx.payment.hfpay-is-open（缺省 false；"1"/"true"/"yes"/"on" 忽略大小写 → true）。
 * **不读 claims/租户配置**（全局环境开关）。副作用：无。
 */
@Schema(name = "PaymentFrontHfpayVersionStatusSuccessEnvelope")
public class PaymentFrontHfpayVersionStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "汇付开关（恒 1 键）")
	public PaymentFrontHfpayVersionStatusDataDoc data;

	@Schema(name = "PaymentFrontHfpayVersionStatusData")
	public static class PaymentFrontHfpayVersionStatusDataDoc {

		@Schema(description = "汇付是否开启（环境配置 hfpay-is-open：1/true/yes/on → true，缺省 false）", example = "false")
		public Boolean hfpay_version_status;
	}
}