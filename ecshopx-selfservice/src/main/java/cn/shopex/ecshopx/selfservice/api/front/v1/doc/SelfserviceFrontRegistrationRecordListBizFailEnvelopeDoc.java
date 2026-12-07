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
 * 仅 OpenAPI 文档；报名记录列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**参数错误：{status}** —— status 传入非空白且非 "0" 的值，
 * 但该值不属于 pending/passed/rejected/verified/canceled（i18n 反查等于原值即判定非法）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationRecordListBizFailEnvelope",
		description = "报名记录列表业务失败信封（HTTP 200，data.status_code=422）")
public class SelfserviceFrontRegistrationRecordListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontRegistrationRecordListBizFailDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationRecordListBizFailData")
	public static class SelfserviceFrontRegistrationRecordListBizFailDataDoc {

		@Schema(description = "错误文案「参数错误：{传入的 status}」", example = "参数错误：unknown")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}