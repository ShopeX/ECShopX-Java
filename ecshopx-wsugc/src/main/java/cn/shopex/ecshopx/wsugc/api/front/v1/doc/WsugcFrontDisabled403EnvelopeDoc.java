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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；wsugc front **账号禁用**信封（**真实 HTTP 403**，Dingo 形态）。
 *
 * <p>证据：claims.disabled 为真 → UnauthorizedException「该账号已被禁用.」，
 * GlobalExceptionHandler 对该固定文案走 403001 分支。
 */
@Schema(name = "WsugcFrontDisabled403Envelope", description = "账号已被禁用（真实 HTTP 403，Dingo 403001）")
public class WsugcFrontDisabled403EnvelopeDoc {

	@Schema(description = "403 data（Dingo 形态）")
	public WsugcFrontDisabled403DataDoc data;

	@Schema(name = "WsugcFrontDisabled403Data")
	public static class WsugcFrontDisabled403DataDoc {

		@Schema(description = "错误文案，固定「该账号已被禁用.」", example = "该账号已被禁用.")
		public String message;

		@Schema(description = "业务码，固定 403001", example = "403001")
		public Integer code;

		@Schema(description = "状态码，固定 403（HTTP 亦为 403）", example = "403")
		public Integer status_code;
	}
}
