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
 * 仅 OpenAPI 文档；数云线下权益创建**业务失败**信封（真实 HTTP 422）。
 *
 * <p>控制器捕获 IllegalArgumentException → {@code {code:422, message:异常文案, data:{}}}，
 * **data 是空对象**（与批量发放的 {@code data:{batchId:""}} 不同）。
 */
@Schema(
		name = "ShuyunOfflineBenefitCreateBizFailEnvelope",
		description = "数云线下权益创建业务失败（HTTP 422；data 为空对象）")
public class ShuyunOfflineBenefitCreateBizFailEnvelopeDoc {

	@Schema(description = "错误码（整数，固定 422）", example = "422")
	public Integer code;

	@Schema(
			description = "业务错误文案",
			example = "NO_MATCHING_COUPON_TEMPLATE",
			allowableValues = {
				"benefitName required",
				"NO_MATCHING_COUPON_TEMPLATE",
				"AMBIGUOUS_COUPON_TEMPLATE_MATCH",
				"startTime and endTime required",
				"invalid startTime or endTime",
				"invalid condition blob"
			})
	public String message;

	@Schema(description = "**空对象**（创建失败不返回任何键）", example = "{}")
	public EmptyDataDoc data;

	@Schema(name = "ShuyunOfflineBenefitCreateBizFailData", description = "空数据对象（创建失败无键）")
	public static class EmptyDataDoc {}
}