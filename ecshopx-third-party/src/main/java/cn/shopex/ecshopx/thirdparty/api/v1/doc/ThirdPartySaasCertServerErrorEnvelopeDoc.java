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

package cn.shopex.ecshopx.thirdparty.api.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；saascert 公开回调未处理异常信封（**真实 HTTP 500**，标准 ApiResult）。
 *
 * <p>本控制器无 {@code @DingoResponse}，{@code GlobalExceptionHandler.handleException} →
 * {@code ApiResult.fail(500, "服务器内部错误")}。
 */
@Schema(
		name = "ThirdPartySaasCertServerErrorEnvelope",
		description = "saascert 公开回调服务器内部错误（真实 HTTP 500，标准 ApiResult）")
public class ThirdPartySaasCertServerErrorEnvelopeDoc {

	@Schema(description = "业务码，固定 500", example = "500")
	public Integer code;

	@Schema(description = "固定文案", example = "服务器内部错误")
	public String msg;
}