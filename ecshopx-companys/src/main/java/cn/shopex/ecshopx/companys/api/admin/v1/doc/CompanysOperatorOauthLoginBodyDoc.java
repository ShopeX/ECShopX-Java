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
 * 仅 OpenAPI 文档；operator oauth 登录请求体（3 键），对应 DTO
 * {@code OperatorOauthLoginRequest}（code/logintype/productModel@JsonProperty product_model）。
 * 控制器仅将 hasText 的键转发 retrieveByCredentials：code、logintype、product_model；
 * 不转发 token/yzm/username/password（故 img_code 校验级别下本接口报「请输入token」，
 * 非 oauthadmin 分支因缺 username/password 多失败）。{@code @FlexibleBody} 缺省 required=true。
 */
@Schema(
		name = "CompanysOperatorOauthLoginBody",
		description = "operator oauth 登录请求体（3 键均字符串；仅 hasText 键转发；典型 logintype=oauthadmin）")
public class CompanysOperatorOauthLoginBodyDoc {

	@Schema(
			description =
					"ShopEx OAuth 授权码（Prism exchangeAuthorizationCode）；oauthadmin 分支必填，空白报「登录账号异常」",
			example = "prism-auth-code")
	public String code;

	@Schema(
			description =
					"登录类型（可选，缺省 localadmin；本接口典型 oauthadmin。其他分支因未转发 username/password 等多失败）",
			example = "oauthadmin")
	public String logintype;

	@Schema(
			description =
					"产品模式（可选，仅 oauthadmin 自动开通时用作新公司 menu_type；缺省 common.product-model，默认 platform）",
			example = "platform")
	public String product_model;
}