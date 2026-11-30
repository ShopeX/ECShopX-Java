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
 * 仅 OpenAPI 文档；获取 oauth 登录链接成功信封，对应
 * {@code ApiResult.ok(Map.of("url", OperatorShopexOAuthAuthorizeUrlService.buildAuthorizeUrl()))}：
 * data 恒 1 键 {url}。URL 纯配置拼接：{common.openapi-shopex-url 缺省 https://openapi.shopex.cn}/oauth/authorize
 * + 固定 query（response_type=code；client_id 仅 prism-core.app-key 非空白时出现；
 * redirect_uri={common.shop-admin-url}iframeLogin；view=ydsaas_iframe_login；reg=ydsaas_login；
 * direct_reg_uri={common.shop-admin-url}；值 URL 编码）。
 */
@Schema(name = "CompanysOperatorAuthorizeUrlSuccessEnvelope")
public class CompanysOperatorAuthorizeUrlSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "OAuth 授权链接（恒 1 键）")
	public CompanysOperatorAuthorizeUrlDataDoc data;

	@Schema(name = "CompanysOperatorAuthorizeUrlData")
	public static class CompanysOperatorAuthorizeUrlDataDoc {

		@Schema(
				description = "Shopex OAuth 授权登录 URL（/oauth/authorize；query 固定键 response_type/client_id（条件）/"
						+ "redirect_uri/view/reg/direct_reg_uri，值 URL 编码；基址与回调来自配置"
						+ " common.openapi-shopex-url / common.shop-admin-url / ecshopx.thirdparty.prism-core.app-key）",
				example =
						"https://openapi.shopex.cn/oauth/authorize?response_type=code&client_id=prism-app-key"
								+ "&redirect_uri=https%3A%2F%2Fshopadmin.example.com%2FiframeLogin"
								+ "&view=ydsaas_iframe_login&reg=ydsaas_login"
								+ "&direct_reg_uri=https%3A%2F%2Fshopadmin.example.com%2F")
		public String url;
	}
}