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
 * 仅 OpenAPI 文档；members front 真实 HTTP 401 Dingo 信封（类级 unauthorized=true）。
 * FrontAuth 拦截器直写（401001）或方法内 UnauthorizedException → GlobalExceptionHandler 固定文案
 * （unauthorizedPassMessage 缺省 false，「还未授权，请授权手机号」等原文案不透出）。
 * members 无 espier Maven 依赖（espier 反向依赖 members），本包重建（同型 EspierFrontUnauthorizedDingoEnvelope）。
 */
@Schema(name = "MembersFrontUnauthorizedDingoEnvelope")
public class MembersFrontUnauthorizedDingoEnvelopeDoc {

	@Schema(description = "Dingo 401 data")
	public MembersFrontUnauthorizedDataDoc data;

	@Schema(name = "MembersFrontUnauthorizedData")
	public static class MembersFrontUnauthorizedDataDoc {

		@Schema(description = "固定文案", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "HTTP 状态码，固定 401", example = "401")
		public Integer status_code;
	}
}
