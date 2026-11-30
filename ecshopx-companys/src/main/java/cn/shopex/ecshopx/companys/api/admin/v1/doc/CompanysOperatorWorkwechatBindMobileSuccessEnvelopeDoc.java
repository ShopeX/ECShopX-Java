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
 * 仅 OpenAPI 文档；绑定企业微信手机号成功信封，对应
 * {@code ApiResult.ok(Map.of("token", operatorJwtIssuerPort.issueToken(newOp)))}：data 恒 1 键 token。
 * token 为 HS256 紧凑 JWT（getLoginToken 载荷 + menu_type + sub/iss/jti/iat/nbf/exp，TTL 缺省 120 分钟）。
 */
@Schema(name = "CompanysOperatorWorkwechatBindMobileSuccessEnvelope")
public class CompanysOperatorWorkwechatBindMobileSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录令牌（恒 1 键，CompanysOperatorWorkwechatBindMobileData）")
	public CompanysOperatorWorkwechatBindMobileDataDoc data;

	@Schema(name = "CompanysOperatorWorkwechatBindMobileData")
	public static class CompanysOperatorWorkwechatBindMobileDataDoc {

		@Schema(
				description = "运营端 JWT（HS256 紧凑串；后续 Authorization: Bearer {token}；TTL 缺省 120 分钟）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature")
		public String token;
	}
}