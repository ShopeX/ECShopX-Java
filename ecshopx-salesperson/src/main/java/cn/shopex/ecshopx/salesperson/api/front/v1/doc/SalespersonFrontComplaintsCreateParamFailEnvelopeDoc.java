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
 * 仅 OpenAPI 文档；提交投诉导购员**参数失败**信封（**HTTP 仍 200**）。
 *
 * <p>**方法级 {@code badRequest = DINGO_422}**（不是 400）→
 * {@code {"data":{message,status_code:422}}}，无 errors。
 *
 * <p>可证文案：**导购更新用户信息错误** —— claims 属性非 Map、claims.user_id 缺失/≤0/空白/字面 "0"/非数字，
 * 或服务层 user_id 超出 int 范围。
 *
 * <p>与 {@code SalespersonFrontComplaintsCreateBizFailEnvelope} 同为 422 形态，
 * 单列一份以区分「身份参数问题」与「业务校验问题」两类文案。
 */
@Schema(
		name = "SalespersonFrontComplaintsCreateParamFailEnvelope",
		description = "提交投诉身份参数失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontComplaintsCreateParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontComplaintsCreateParamFailDataDoc data;

	@Schema(name = "SalespersonFrontComplaintsCreateParamFailData")
	public static class SalespersonFrontComplaintsCreateParamFailDataDoc {

		@Schema(description = "错误文案，固定「导购更新用户信息错误」", example = "导购更新用户信息错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（方法级 DINGO_422）", example = "422")
		public Integer status_code;
	}
}