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
 * 仅 OpenAPI 文档；微信 oauth 登录「已绑定」成功信封（HTTP 200，code=200），对应
 * {@code WechatOauthLoginSuccess} 分支：data 恒 7 键（status=success）。
 * token 为 HS256 紧凑 JWT（getLoginToken 载荷 + menu_type + sub/iss/jti/iat/nbf/exp，TTL 缺省 120 分钟）；
 * company_id/app_id/openid/unionid 固定空串、app_type 固定 wx（与 unbound 形态键位对齐）。
 */
@Schema(name = "CompanysOperatorWechatOauthLoginSuccessEnvelope")
public class CompanysOperatorWechatOauthLoginSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录成功结果（恒 7 键，CompanysOperatorWechatOauthLoginSuccessData）")
	public CompanysOperatorWechatOauthLoginSuccessDataDoc data;

	@Schema(name = "CompanysOperatorWechatOauthLoginSuccessData")
	public static class CompanysOperatorWechatOauthLoginSuccessDataDoc {

		@Schema(description = "登录结果标记，本形态固定 success", example = "success")
		public String status;

		@Schema(
				description = "运营端 JWT（HS256 紧凑串；后续 Authorization: Bearer {token}；TTL 缺省 120 分钟）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJpZCIsImNvbXBhbnlfaWQiOjEwMH0.signature")
		public String token;

		@Schema(description = "本形态固定空串（与 unbound 形态键位对齐）", example = "")
		public String company_id;

		@Schema(description = "本形态固定空串", example = "")
		public String app_id;

		@Schema(description = "应用类型，固定 wx", example = "wx")
		public String app_type;

		@Schema(description = "本形态固定空串", example = "")
		public String openid;

		@Schema(description = "本形态固定空串", example = "")
		public String unionid;
	}
}