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
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；门店签到码**字段校验失败**信封（**HTTP 仍 200**，
 * {@code {"data":{message,errors,status_code:422}}}）。
 *
 * <p>证据：服务抛 {@code BadRequestException("参数错误.", errors, 422)}，
 * 由 {@code SalespersonFrontV1BadRequestFieldErrorsAdvice}（basePackages salesperson.api.front.v1，
 * HIGHEST_PRECEDENCE）渲染 —— **embedded 422 覆盖方法级 DINGO_400 的默认 400**。
 *
 * <p>可达 errors 组合：
 * <ul>
 *   <li>type 与 distributor_id 都缺 → 两键均 {@code ["validation.required"]}</li>
 *   <li>仅 type 缺 → {@code {"type":["validation.required"]}}</li>
 *   <li>仅 distributor_id 缺 → {@code {"distributor_id":["validation.required"]}}</li>
 *   <li>type 不是 signin/signout → {@code {"type":["validation.in"]}}</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontSigninQrcodeFieldFailEnvelope",
		description = "门店签到码字段校验失败信封（HTTP 200，data.status_code=422，带 errors）")
public class SalespersonFrontSigninQrcodeFieldFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontSigninQrcodeFieldFailDataDoc data;

	@Schema(name = "SalespersonFrontSigninQrcodeFieldFailData")
	public static class SalespersonFrontSigninQrcodeFieldFailDataDoc {

		@Schema(description = "错误文案，固定「参数错误.」", example = "参数错误.")
		public String message;

		@Schema(
				description = "字段错误（键为 type / distributor_id；值为 validation.required 或 validation.in）",
				example = "{\"type\":[\"validation.in\"]}")
		public Map<String, List<String>> errors;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}