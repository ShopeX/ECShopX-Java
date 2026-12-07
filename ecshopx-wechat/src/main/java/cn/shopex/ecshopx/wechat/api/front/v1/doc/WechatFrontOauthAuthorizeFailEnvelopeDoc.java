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
 * 仅 OpenAPI 文档；oauth 授权**失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**授权失败**（嵌入 **422**）—— 换票分支 token/code/appid 任一键缺失或为 null；
 *       appid 查无密钥；Redis 授权码不存在/解析失败；成功分支状态非「已扫码」；登录编排失败</li>
 *   <li>**当前公众号或小程序未绑定或已解绑，请重新授权**（嵌入 **400** + 业务码 **400001**）——
 *       微信 jscode2session 返回业务错误</li>
 *   <li>**小程序信息错误，请联系供应商！**（嵌入 **422**）—— jscode2session 未返回 openid</li>
 *   <li>**授权码已被使用**（嵌入 **422**）—— 成功分支 Redis 状态不是「已扫码(1)」</li>
 * </ul>
 *
 * <p>另有登录编排/序列化异常时的**原始异常 message**（同 422 形态）。
 */
@Schema(
		name = "WechatFrontOauthAuthorizeFailEnvelope",
		description = "oauth 授权失败信封（HTTP 200；微信业务错误 400+400001，其余 422）")
public class WechatFrontOauthAuthorizeFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontOauthAuthorizeFailDataDoc data;

	@Schema(name = "WechatFrontOauthAuthorizeFailData")
	public static class WechatFrontOauthAuthorizeFailDataDoc {

		@Schema(
				description = "错误文案（异常透传分支为运行时文案）",
				example = "授权失败",
				allowableValues = {
					"授权失败", "当前公众号或小程序未绑定或已解绑，请重新授权",
					"小程序信息错误，请联系供应商！", "授权码已被使用"
				})
		public String message;

		@Schema(description = "业务码（**仅微信业务错误分支出现，固定 400001**）", example = "400001")
		public Integer code;

		@Schema(
				description = "嵌入状态码（微信业务错误 400；其余 422；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
