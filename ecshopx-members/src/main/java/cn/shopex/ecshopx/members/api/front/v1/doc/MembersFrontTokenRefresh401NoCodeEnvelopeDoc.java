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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 C端刷新token 真实 401 Dingo 信封（**无 code 键形态**，类级 unauthorized=true）。
 * 证据：GlobalExceptionHandler.handleUnauthorizedByAnnotation——
 * Bearer 前缀缺失/空 token（H5MemberTokenRefreshService 英文长句）与黑名单
 * （H5JwtBlacklistPort.TOKEN_BLACKLISTED_MESSAGE=The token has been blacklisted）走
 * dingoStyleUnauthorized401NoBusinessCode → {"data":{message:原文案,status_code:401}}（**原文透出、无 code**）；
 * 其余校验失败（签名/issuer/claims/刷新窗口 now-iat>refresh-ttl-minutes）→ 固定 Unable to authenticate user. + code=401001
 * （见 MembersFrontUnauthorizedDingoEnvelope）。
 */
@Schema(
		name = "MembersFrontTokenRefresh401NoCodeEnvelope",
		description = "刷新token 401 无业务码形态（Bearer 缺失/黑名单，原文透出）")
public class MembersFrontTokenRefresh401NoCodeEnvelopeDoc {

	@Schema(description = "Dingo 401 data（无 code 键）")
	public MembersFrontTokenRefresh401NoCodeDataDoc data;

	@Schema(name = "MembersFrontTokenRefresh401NoCodeData")
	public static class MembersFrontTokenRefresh401NoCodeDataDoc {

		@Schema(description = "原文案：Failed to authenticate because of bad credentials or an invalid authorization header. / The token has been blacklisted",
				example = "The token has been blacklisted")
		public String message;

		@Schema(description = "HTTP 状态码，固定 401", example = "401")
		public Integer status_code;
	}
}
