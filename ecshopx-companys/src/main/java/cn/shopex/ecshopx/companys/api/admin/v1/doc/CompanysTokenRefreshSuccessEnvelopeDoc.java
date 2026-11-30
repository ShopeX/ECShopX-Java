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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；刷新token成功信封，对应
 * {@code ApiResult.ok(Map.of("result", Boolean.TRUE))}（OperatorsController.tokenRefresh:1880）。
 * **新 JWT 经响应头 Authorization: Bearer &lt;newJwt&gt; 返回**（不在 body）。
 * 副作用（{@code OperatorJwtIssuer.refreshAccessToken}:117-139）：旧 token 加入黑名单
 * （TTL=旧 exp-now）、会话 operator_id 附着、签发新 JWT。
 */
@Schema(name = "CompanysTokenRefreshSuccessEnvelope")
public class CompanysTokenRefreshSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "刷新结果（恒 1 键；新 JWT 在响应头 Authorization）")
	public CompanysTokenRefreshDataDoc data;

	@Schema(name = "CompanysTokenRefreshData")
	public static class CompanysTokenRefreshDataDoc {

		@Schema(description = "固定 true（旧 token 已作废，新 token 见响应头 Authorization: Bearer）", example = "true")
		public Boolean result;
	}
}