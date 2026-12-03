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
 * 仅 OpenAPI 文档；汇付版本状态成功信封（**标准 ApiResult**，PaymentController.getHfpayVersionStatus:137）。
 * data 恒 1 键 hfpay_version_status（Boolean；HfpayVersionStatusService.getHfpayVersionStatus:33-36）：
 * 平台配置 ecshopx.payment.hfpay-is-open（缺省 false）——"1"/"true"/"yes"/"on"（忽略大小写）→ true，其余 → false。
 * **纯平台配置读取，与公司无关**；无入参、无副作用；GET 不触发 @ShopLog。
 * @Activated(routeAlias="trade.payment.hfpay.status")。
 */
@Schema(name = "PaymentHfpayVersionStatusSuccessEnvelope")
public class PaymentHfpayVersionStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "汇付版本状态（恒 1 键）")
	public PaymentHfpayVersionStatusDataDoc data;

	@Schema(name = "PaymentHfpayVersionStatusData")
	public static class PaymentHfpayVersionStatusDataDoc {

		@Schema(description = "汇付新版开关（Boolean；平台配置 hfpay-is-open：1/true/yes/on 忽略大小写 → true，缺省 false）",
				example = "false")
		public Boolean hfpay_version_status;
	}
}