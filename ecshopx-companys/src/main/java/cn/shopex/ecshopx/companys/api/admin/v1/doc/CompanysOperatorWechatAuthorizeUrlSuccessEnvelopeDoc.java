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
 * 仅 OpenAPI 文档；获取微信 oauth 登录链接成功信封，对应
 * {@code ApiResult.ok(Map.of("url", safeUrl))}：data 恒 1 键 url。
 * url 为公众号网页授权（snsapi_userinfo）跳转链接（authorized 含 component_appid / direct 仅 appid）；
 * 入参不足以拼链时为空串。纯拼接，不请求微信接口。
 */
@Schema(name = "CompanysOperatorWechatAuthorizeUrlSuccessEnvelope")
public class CompanysOperatorWechatAuthorizeUrlSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "授权链接（恒 1 键，CompanysOperatorWechatAuthorizeUrlData）")
	public CompanysOperatorWechatAuthorizeUrlDataDoc data;

	@Schema(name = "CompanysOperatorWechatAuthorizeUrlData")
	public static class CompanysOperatorWechatAuthorizeUrlDataDoc {

		@Schema(
				description = "微信 oauth 授权 URL（snsapi_userinfo；不足以拼链时为空串）",
				example = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=wx123&redirect_uri=https%3A%2F%2Fh5.example.com%2Fauth&response_type=code&scope=snsapi_userinfo&state=uuid&connect_redirect=1#wechat_redirect")
		public String url;
	}
}