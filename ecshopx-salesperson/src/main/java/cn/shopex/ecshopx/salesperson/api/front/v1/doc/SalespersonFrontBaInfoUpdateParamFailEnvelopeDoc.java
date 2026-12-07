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
 * 仅 OpenAPI 文档；更新导购敏感信息**参数失败**信封（**HTTP 仍 200**，方法级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>唯一可证文案：**导购身份无效**（控制器内硬编码）——
 * {@code @QywxSalespersonAuth} 已放行但请求属性非 Map，或 auth.salesperson_id 缺失/≤0/空白/字面 "0"/非数字。
 *
 * <p>与拦截器直写的**真实 HTTP 401**（{@code SalespersonFrontQywxAuth401Envelope}）区分：
 * 本形态是方法体内的防御分支。
 */
@Schema(
		name = "SalespersonFrontBaInfoUpdateParamFailEnvelope",
		description = "更新导购敏感信息参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontBaInfoUpdateParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontBaInfoUpdateParamFailDataDoc data;

	@Schema(name = "SalespersonFrontBaInfoUpdateParamFailData")
	public static class SalespersonFrontBaInfoUpdateParamFailDataDoc {

		@Schema(description = "错误文案，固定「导购身份无效」", example = "导购身份无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}