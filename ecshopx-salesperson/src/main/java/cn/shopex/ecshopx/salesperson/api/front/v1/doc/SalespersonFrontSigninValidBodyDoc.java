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
 * 仅 OpenAPI 文档；签到校验请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道按 Content-Type 分叉**：含 application/json → query/form 后 {@code putAll(body)}
 * （body 覆盖同名 query）；其他 Content-Type → 只用 body。
 *
 * <p>**只读 token 一个键**（即「门店签到码」返回的 access_token / 二维码 t 参数）。
 */
@Schema(name = "SalespersonFrontSigninValidBody", description = "签到校验请求体（只读 token）")
public class SalespersonFrontSigninValidBodyDoc {

	@Schema(
			description = "签到令牌（**必填**；缺失/空白 → 嵌入 422「参数错误.」带 errors.token=validation.required）",
			example = "Ab3xY9kZq1w2",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object token;
}