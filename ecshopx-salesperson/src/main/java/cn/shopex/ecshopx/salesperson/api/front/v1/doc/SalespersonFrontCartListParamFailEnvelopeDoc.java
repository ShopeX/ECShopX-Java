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
 * 仅 OpenAPI 文档；导购购物车列表**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案（控制器内硬编码）：
 * <ul>
 *   <li>**导购身份无效** —— {@code @QywxSalespersonAuth} 已放行但请求属性非 Map</li>
 *   <li>**企业信息有误** —— auth.company_id 宽松解析后 ≤0</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontCartListParamFailEnvelope",
		description = "导购购物车列表参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontCartListParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontCartListParamFailDataDoc data;

	@Schema(name = "SalespersonFrontCartListParamFailData")
	public static class SalespersonFrontCartListParamFailDataDoc {

		@Schema(description = "错误文案（导购身份无效 / 企业信息有误）", example = "企业信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}