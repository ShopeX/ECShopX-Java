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
 * 仅 OpenAPI 文档；wsugc front **鉴权失败**信封（**真实 HTTP 401**，Dingo 形态）。
 *
 * <p>证据：createComment 自行调用 H5BearerJwtClaimsService.verifyAndExtractClaims，
 * 失败抛 UnauthorizedException「无权访问该API,非法访问！」；claims.disabled 为真抛「该账号已被禁用.」。
 * 类级 unauthorized=true 且未开 passMessage → **固定英文文案** + code 401001。
 */
@Schema(
		name = "WsugcFrontUnauthorized401Envelope",
		description = "未登录/claims 无效（真实 HTTP 401，Dingo 401001）")
public class WsugcFrontUnauthorized401EnvelopeDoc {

	@Schema(description = "401 data（Dingo 形态）")
	public WsugcFrontUnauthorized401DataDoc data;

	@Schema(name = "WsugcFrontUnauthorized401Data")
	public static class WsugcFrontUnauthorized401DataDoc {

		@Schema(description = "错误文案（固定英文，覆盖原文）", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（HTTP 亦为 401）", example = "401")
		public Integer status_code;
	}
}
