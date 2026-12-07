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
 * 仅 OpenAPI 文档；扫条形码加入购物车**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>唯一可证文案：**导购身份无效** —— {@code @QywxSalespersonAuth} 已放行但请求属性非 Map。
 */
@Schema(
		name = "SalespersonFrontScancodeAddcartParamFailEnvelope",
		description = "扫码加购参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontScancodeAddcartParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontScancodeAddcartParamFailEnvelopeDataDoc data;

	@Schema(name = "SalespersonFrontScancodeAddcartParamFailData")
	public static class SalespersonFrontScancodeAddcartParamFailEnvelopeDataDoc {

		@Schema(description = "错误文案（见类注释）", example = "导购身份无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
