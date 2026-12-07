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
 * 仅 OpenAPI 文档；oauth 授权响应（**非 ApiResult：{"data":{"status":true}}，无 code/msg**，
 * wechat front WxappController.authorizeOauthLogin）。
 *
 * <p>**成功恒返回 status=true**（布尔常量，与请求里的 status 无关；请求 status 为假时走失败落库流程，
 * 但只要不抛错同样返回 true）。
 *
 * <p>**副作用**：更新 Redis member:oauth:login:{token} 的 status（成功→2 并写入登录 JWT，失败→3），
 * **保留原 TTL**；成功分支还会走 H5 登录编排签发 JWT；换票分支调用微信 jscode2session。
 */
@Schema(
		name = "WechatFrontOauthAuthorizeBodyResp",
		description = "oauth 授权响应（裸 {data:{status:true}}，无 code/msg）")
public class WechatFrontOauthAuthorizeRespDoc {

	@Schema(description = "授权结果包装（恒 1 键）")
	public WechatFrontOauthAuthorizeRespDataDoc data;

	@Schema(name = "WechatFrontOauthAuthorizeRespData", description = "授权结果（status 恒 true）")
	public static class WechatFrontOauthAuthorizeRespDataDoc {

		@Schema(description = "**恒 true**（失败以业务错误信封返回，不会返回 false）", example = "true")
		public Boolean status;
	}
}
