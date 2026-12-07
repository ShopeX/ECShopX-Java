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
 * 仅 OpenAPI 文档；完成导购分享任务**参数失败**信封（**HTTP 仍 200**，方法级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案：
 * <ul>
 *   <li>**导购id必填** —— salesperson_id 缺失/空白（**先于其他校验**）</li>
 *   <li>**导购更新用户信息错误** —— claims 属性非 Map、user_id 缺失/≤0/空白/字面 "0"/非数字</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontTaskShareParamFailEnvelope",
		description = "导购分享任务参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontTaskShareParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontTaskShareParamFailEnvelopeDataDoc data;

	@Schema(name = "SalespersonFrontTaskShareParamFailData")
	public static class SalespersonFrontTaskShareParamFailEnvelopeDataDoc {

		@Schema(description = "错误文案（导购id必填 / 导购更新用户信息错误）", example = "导购id必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
