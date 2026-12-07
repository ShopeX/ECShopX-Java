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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名活动详情**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**活动不存在** —— 按 (company_id, activity_id) 查无
 * （activity_id 缺省 0 时同样命中）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationActivityDetailBizFailEnvelope",
		description = "报名活动详情业务失败信封（HTTP 200，data.status_code=422）")
public class SelfserviceFrontRegistrationActivityDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontRegistrationActivityDetailBizFailDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationActivityDetailBizFailData")
	public static class SelfserviceFrontRegistrationActivityDetailBizFailDataDoc {

		@Schema(description = "错误文案，固定「活动不存在」", example = "活动不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}