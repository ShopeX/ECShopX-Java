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
 * 仅 OpenAPI 文档；获取 oauth 登出链接成功信封，对应
 * {@code ApiResult.ok(Map.of("url", OperatorShopexOAuthAuthorizeUrlService.buildOauthLogoutUrl()))}：data 恒 1 键 url。
 * 纯配置拼接：基址 common.openapi-shopex-url（缺省 https://openapi.shopex.cn，去尾部斜杠）+ /oauth/logout?redirect_uri=
 * URLEncode(common.shop-admin-url + "login")。
 */
@Schema(name = "CompanysOperatorOauthLogoutSuccessEnvelope")
public class CompanysOperatorOauthLogoutSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登出链接（恒 1 键，CompanysOperatorOauthLogoutData）")
	public CompanysOperatorOauthLogoutDataDoc data;

	@Schema(name = "CompanysOperatorOauthLogoutData")
	public static class CompanysOperatorOauthLogoutDataDoc {

		@Schema(
				description = "ShopEx OAuth 登出链接（redirect_uri 指向 shop-admin-url + login，URL 编码）",
				example = "https://openapi.shopex.cn/oauth/logout?redirect_uri=https%3A%2F%2Fshopadmin.example.com%2Flogin")
		public String url;
	}
}