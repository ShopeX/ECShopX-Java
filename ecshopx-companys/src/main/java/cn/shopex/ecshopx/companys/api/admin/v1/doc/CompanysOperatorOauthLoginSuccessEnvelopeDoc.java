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
 * 仅 OpenAPI 文档；operator oauth 登录成功信封，对应
 * {@code ApiResult.ok(Map.of("token", operatorJwtIssuerPort.issueToken(newOperator)))}：data 恒 1 键 token。
 * token 为 HS256 紧凑 JWT（OperatorJwtIssuer）：声明来自 getLoginToken 载荷
 * （id/company_id/mobile/operator_type/is_authorizer/logintype/merchant_id/distributor_ids/menu_type）
 * + sub/iss（缺省 ecshopx）/jti/iat/nbf/exp（TTL JWT_TTL 缺省 120 分钟）。
 */
@Schema(name = "CompanysOperatorOauthLoginSuccessEnvelope")
public class CompanysOperatorOauthLoginSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录令牌（恒 1 键，CompanysOperatorOauthLoginData）")
	public CompanysOperatorOauthLoginDataDoc data;

	@Schema(name = "CompanysOperatorOauthLoginData")
	public static class CompanysOperatorOauthLoginDataDoc {

		@Schema(
				description = "运营端 JWT（HS256 紧凑串；后续 Authorization: Bearer {token}；TTL 缺省 120 分钟）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature")
		public String token;
	}
}