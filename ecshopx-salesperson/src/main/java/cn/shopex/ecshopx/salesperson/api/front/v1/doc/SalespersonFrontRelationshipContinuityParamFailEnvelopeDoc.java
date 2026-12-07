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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；关系延续埋点**参数失败**信封（**HTTP 仍 200**，方法级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>唯一可证文案：**参数不正确** —— event_type / event_id / user_type / user_id
 * 任一为 null、空串或字面 "0"（**不 trim，纯空白串不触发**）。
 */
@Schema(
		name = "SalespersonFrontRelationshipContinuityParamFailEnvelope",
		description = "关系延续埋点参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontRelationshipContinuityParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontRelationshipContinuityParamFailDataDoc data;

	@Schema(name = "SalespersonFrontRelationshipContinuityParamFailData")
	public static class SalespersonFrontRelationshipContinuityParamFailDataDoc {

		@Schema(description = "错误文案，固定「参数不正确」", example = "参数不正确")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}