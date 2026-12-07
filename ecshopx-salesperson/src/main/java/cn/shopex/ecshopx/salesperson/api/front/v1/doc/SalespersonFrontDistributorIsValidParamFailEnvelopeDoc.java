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
 * 仅 OpenAPI 文档；校验导购员的店铺信息**参数失败**信封（**HTTP 仍 200**，
 * 方法级 {@code badRequest = DINGO_400} → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案（控制器内硬编码，按校验顺序）：
 * <ul>
 *   <li>**导购员id不能为空** —— salesperson_id 缺失/空白（**先于 distributor_id 校验**）</li>
 *   <li>**店铺id不能为空** —— distributor_id 缺失/空白</li>
 *   <li>**企业信息有误** —— 鉴权属性非 Map，或 auth.company_id 缺失/空白/非数字/≤0</li>
 * </ul>
 *
 * <p>**注意**：ID 非数字或为负 **不在此形态**，而是返回 {@code status:false}。
 */
@Schema(
		name = "SalespersonFrontDistributorIsValidParamFailEnvelope",
		description = "校验导购员店铺参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontDistributorIsValidParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontDistributorIsValidParamFailDataDoc data;

	@Schema(name = "SalespersonFrontDistributorIsValidParamFailData")
	public static class SalespersonFrontDistributorIsValidParamFailDataDoc {

		@Schema(
				description = "错误文案（导购员id不能为空 / 店铺id不能为空 / 企业信息有误）",
				example = "导购员id不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}