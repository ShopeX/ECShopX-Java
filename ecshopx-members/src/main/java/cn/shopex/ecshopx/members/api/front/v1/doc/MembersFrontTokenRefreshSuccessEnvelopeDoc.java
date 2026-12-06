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
 * 仅 OpenAPI 文档；H5 C端刷新token成功信封（标准 ApiResult，front MembersController.tokenRefresh）。
 * 证据：{@code H5MemberTokenRefreshService.tokenRefresh} → {@code H5JwtIssuer.refreshAccessToken}——
 * data 恒 1 键 result=true；**新 JWT 经响应头 Authorization: Bearer 返回**（不在 body）。
 * 副作用：旧 token 加入黑名单（TTL=旧 exp）；签发新 HS256 JWT（claims 保留，缺 id 时回填 sub）。
 */
@Schema(name = "MembersFrontTokenRefreshSuccessEnvelope")
public class MembersFrontTokenRefreshSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "刷新结果（恒 1 键；新 JWT 在响应头 Authorization）")
	public MembersFrontTokenRefreshDataDoc data;

	@Schema(name = "MembersFrontTokenRefreshData")
	public static class MembersFrontTokenRefreshDataDoc {

		@Schema(description = "固定 true（旧 token 已加入黑名单，新 token 见响应头 Authorization: Bearer）", example = "true")
		public Boolean result;
	}
}
