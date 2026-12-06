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
 * 仅 OpenAPI 文档；H5 信任登录参数成功信封（标准 ApiResult，front TrustLoginController.getTrustLoginParams）。
 * 证据：{@code TrustLoginParamsService.getTrustLoginParams}——**data 四形态（按 version_tag × trustlogin_tag）**：
 * standard+weixin → {config_info（front 脱敏 5 键行或 []）, redirect_url（微信扫码授权 URL）}；
 * touch+weixin → {oauth_url（公众号 snsapi_userinfo 授权 URL，拼链不足 → ""）}；
 * touch+apple/google/facebook/line → {oauth_url（第三方授权 URL；apple 携 form_post+state）}；
 * 其他组合 → []；未知 version_tag → {}（空对象）。
 * 副作用：配置 merge 回写 Redis；apple 分支 state→host 绑定写 Redis；无第三方网络调用（仅拼 URL）。
 */
@Schema(name = "MembersFrontTrustLoginParamsSuccessEnvelope")
public class MembersFrontTrustLoginParamsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**四形态**：standard+weixin {config_info,redirect_url}；touch+weixin/social {oauth_url}；其他组合 []；未知版本 {}",
			oneOf = {
				MembersFrontTrustLoginParamsStandardDataDoc.class,
				MembersFrontTrustLoginParamsOauthDataDoc.class
			})
	public Object data;

	@Schema(name = "MembersFrontTrustLoginParamsStandardData", description = "standard+weixin 形态（恒 2 键）")
	public static class MembersFrontTrustLoginParamsStandardDataDoc {

		@Schema(description = "微信配置行（front 脱敏 5 键，无 secret；配置空 → []）",
				oneOf = {MembersFrontTrustLoginListSuccessEnvelopeDoc.MembersFrontTrustLoginListRowDoc.class})
		public Object config_info;

		@Schema(description = "微信扫码登录授权 URL（open.weixin.qq.com/connect/qrconnect；app_id 空时仍拼链）",
				example = "https://open.weixin.qq.com/connect/qrconnect?appid=wx123&redirect_uri=https%3A%2F%2Fh5.example.com")
		public String redirect_url;
	}

	@Schema(name = "MembersFrontTrustLoginParamsOauthData", description = "touch 形态（恒 1 键 oauth_url）")
	public static class MembersFrontTrustLoginParamsOauthDataDoc {

		@Schema(description = "授权 URL（weixin=公众号 snsapi_userinfo，拼链不足 → \"\"；apple/google/facebook/line=第三方授权页，apple 携 response_mode=form_post&state）",
				example = "https://appleid.apple.com/auth/authorize?client_id=com.example.app&response_type=code&response_mode=form_post")
		public String oauth_url;
	}
}
