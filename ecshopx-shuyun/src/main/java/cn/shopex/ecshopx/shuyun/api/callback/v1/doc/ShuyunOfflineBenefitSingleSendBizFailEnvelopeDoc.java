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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云线下权益单笔发放**业务失败**信封（真实 HTTP 422）。
 *
 * <p>控制器捕获 IllegalArgumentException → {@code {code:422, message:异常文案,
 * data:{batchId:"", benefitCode:""}}}（**两个占位键均为空串**）。
 *
 * <p>可能文案：requestId required、benefitId required、customerId required、benefit not found。
 */
@Schema(
		name = "ShuyunOfflineBenefitSingleSendBizFailEnvelope",
		description = "数云线下权益单笔发放业务失败（HTTP 422；data 两键均空串）")
public class ShuyunOfflineBenefitSingleSendBizFailEnvelopeDoc {

	@Schema(description = "错误码（整数，固定 422）", example = "422")
	public Integer code;

	@Schema(
			description = "业务错误文案",
			example = "customerId required",
			allowableValues = {
				"requestId required", "benefitId required", "customerId required", "benefit not found"
			})
	public String message;

	@Schema(description = "占位数据（两键恒空串）")
	public ShuyunOfflineBenefitSingleSendBizFailDataDoc data;

	@Schema(name = "ShuyunOfflineBenefitSingleSendBizFailData")
	public static class ShuyunOfflineBenefitSingleSendBizFailDataDoc {

		@Schema(description = "批次 ID（**失败时恒空串**）", example = "")
		public String batchId;

		@Schema(description = "券码（**失败时恒空串**）", example = "")
		public String benefitCode;
	}
}