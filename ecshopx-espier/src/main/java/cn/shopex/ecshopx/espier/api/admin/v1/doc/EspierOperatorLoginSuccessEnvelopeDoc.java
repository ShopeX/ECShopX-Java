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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；登录成功信封（**标准 ApiResult**，{@code ApiResult.ok({token})}，AuthController.login）。
 * data 恒 1 键 token（string，运营端 JWT）。证据：{@code OperatorLoginFacade.login} →
 * {@code OperatorAuthService.retrieveByCredentials}（按 logintype 分支取操作员）→
 * {@code CompanysActivationService.getLoginToken}（company_id/mobile/operator_id 缺失 → 422「登录账号异常」；
 * 非 SaaS 且公司不匹配 → 422「请使用授权的账号登录」；写 select_distributor Redis 键）→
 * {@code OperatorJwtIssuer.issueToken} 签发 JWT。
 * 本端点匿名公开（登录入口；JWT Filter 与 AdminAuth exclude 均豁免）。
 */
@Schema(name = "EspierOperatorLoginSuccessEnvelope")
public class EspierOperatorLoginSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录结果（恒 1 键 token）")
	public EspierOperatorLoginDataDoc data;

	@Schema(name = "EspierOperatorLoginData")
	public static class EspierOperatorLoginDataDoc {

		@Schema(description = "运营端 JWT（后续 admin 接口 Authorization: Bearer 使用）", example = "eyJhbGciOiJIUzUxMiJ9...")
		public String token;
	}
}