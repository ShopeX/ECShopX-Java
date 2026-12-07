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
 * 仅 OpenAPI 文档；公众号 OAuth 获取 openid **失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**当前账号未绑定公众号或小程序，请先授权绑定**（嵌入 **400**）——
 *       getWoaApp 抛「公众号信息有误！」时被转成 BadRequestException</li>
 *   <li>**缺少参数**（嵌入 **422**）—— code 为 null/空串/字面 "0"</li>
 *   <li>**公众号信息有误！**（嵌入 **422**）—— woaApp 非 Map 或模式/配置非法</li>
 *   <li>**微信接口调用失败**（嵌入 **422**）—— 微信 HTTP 非 2xx / 空响应 / 网络异常</li>
 *   <li>**该账号不在店务应用可见范围内**（嵌入 **422**）—— 换取结果无 openid 且微信未给出 errmsg</li>
 *   <li>**微信 errmsg 原样**（嵌入 **422**）—— errcode≠0 且 errmsg 非空时直接透传微信文案</li>
 * </ul>
 */
@Schema(
		name = "WechatFrontOauthOpenIdFailEnvelope",
		description = "公众号 OAuth openid 失败信封（HTTP 200；未绑定 400，其余 422）")
public class WechatFrontOauthOpenIdFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontOauthOpenIdFailDataDoc data;

	@Schema(name = "WechatFrontOauthOpenIdFailData")
	public static class WechatFrontOauthOpenIdFailDataDoc {

		@Schema(
				description = "错误文案（**微信 errmsg 分支为运行时原样文案**，不在此枚举内）",
				example = "缺少参数",
				allowableValues = {
					"当前账号未绑定公众号或小程序，请先授权绑定", "缺少参数", "公众号信息有误！",
					"微信接口调用失败", "该账号不在店务应用可见范围内"
				})
		public String message;

		@Schema(
				description = "嵌入状态码（未绑定分支 400；其余 422；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
