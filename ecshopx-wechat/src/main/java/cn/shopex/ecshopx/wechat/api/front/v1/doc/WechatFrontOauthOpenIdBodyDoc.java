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
 * 仅 OpenAPI 文档；公众号 OAuth 获取 openid 响应（**非 ApiResult：{"data":{"open_id":...}}，无 code/msg**，
 * wechat front WxappController.getOpenId → WxappOAuthGetOpenIdService.getOpenId）。
 *
 * <p>流程：code 校验 → getWoaApp(companyId, weixin, touch) 取公众号上下文 →
 * 调微信 **sns/oauth2/access_token**（第三方平台模式带 component）换 openid。
 * **openid 为空即抛错**，故成功时 open_id 恒非空。
 *
 * <p>**副作用**：调用微信 OAuth 接口（外部 HTTP GET）；其余只读配置。
 */
@Schema(
		name = "WechatFrontOauthOpenIdBody",
		description = "公众号 OAuth openid 响应（裸 {data:{open_id}}，无 code/msg）")
public class WechatFrontOauthOpenIdBodyDoc {

	@Schema(description = "openid 包装（恒 1 键）")
	public WechatFrontOauthOpenIdDataDoc data;

	@Schema(name = "WechatFrontOauthOpenIdData", description = "openid（恒 1 键，非空）")
	public static class WechatFrontOauthOpenIdDataDoc {

		@Schema(description = "微信 openid（**成功时恒非空**；为空会抛业务错误）", example = "oABC1234567890")
		public String open_id;
	}
}
