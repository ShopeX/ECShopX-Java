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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信登录跳转响应（**非 ApiResult：{"data":{"redirect_url":...}}，无 code/msg**，
 * wechat front WxappController.oauthRedirectUrl → WxappOAuthRedirectUrlService.oauthRedirectUrl）。
 *
 * <p>按公司查公众号授权行（wechat_auth）：is_direct≠0 → **direct 模式**（用 app_id+secret）；
 * 否则 **authorized 模式**（第三方平台，URL 带 component_appid）。
 * 生成 **snsapi_base** 授权页 URL（含随机 state、connect_redirect=1#wechat_redirect）。
 *
 * <p>**redirect_url 可为空串**：url 空白、授权上下文为空、appid 或平台 component_appid 缺失时返回 ""。
 *
 * <p>副作用：无（只读 DB/配置；纯 URL 拼接，不调用微信）。
 */
@Schema(
		name = "WechatFrontOauthRedirectUrlBody",
		description = "微信登录跳转响应（裸 {data:{redirect_url}}，无 code/msg）")
public class WechatFrontOauthRedirectUrlBodyDoc {

	@Schema(description = "跳转地址包装（恒 1 键）")
	public WechatFrontOauthRedirectUrlDataDoc data;

	@Schema(name = "WechatFrontOauthRedirectUrlData", description = "跳转地址（恒 1 键，可为空串）")
	public static class WechatFrontOauthRedirectUrlDataDoc {

		@Schema(
				description = "微信 snsapi_base 授权页 URL（**url 空白/appid 或 component_appid 缺失时为空串**）",
				example = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=wx123&redirect_uri=https%3A%2F%2Fm.example.com&response_type=code&scope=snsapi_base&state=uuid&connect_redirect=1#wechat_redirect")
		public String redirect_url;
	}
}
