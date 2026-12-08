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
 * 仅 OpenAPI 文档；数云线下权益批量发放**业务失败**信封（真实 HTTP 422，code/message/data 三键）。
 *
 * <p>控制器捕获 IllegalArgumentException → {@code {code:422, message:异常文案, data:{batchId:""}}}。
 *
 * <p>可能文案：requestId required、benefitId required、customerList must be array、
 * customerList must not be empty、customerList exceeds 1000、benefit not found、
 * customerList entries must be string or int、empty customerId in customerList。
 */
@Schema(
		name = "ShuyunOfflineBenefitBatchSendBizFailEnvelope",
		description = "数云线下权益批量发放业务失败（HTTP 422；data.batchId 为空串）")
public class ShuyunOfflineBenefitBatchSendBizFailEnvelopeDoc {

	@Schema(description = "错误码（整数，固定 422）", example = "422")
	public Integer code;

	@Schema(
			description = "业务错误文案",
			example = "customerList must not be empty",
			allowableValues = {
				"requestId required",
				"benefitId required",
				"customerList must be array",
				"customerList must not be empty",
				"customerList exceeds 1000",
				"benefit not found",
				"customerList entries must be string or int",
				"empty customerId in customerList"
			})
	public String message;

	@Schema(description = "占位数据（batchId 恒空串）")
	public ShuyunOfflineBenefitBatchSendBizFailDataDoc data;

	@Schema(name = "ShuyunOfflineBenefitBatchSendBizFailData")
	public static class ShuyunOfflineBenefitBatchSendBizFailDataDoc {

		@Schema(description = "批次 ID（**失败时恒空串**）", example = "")
		public String batchId;
	}
}