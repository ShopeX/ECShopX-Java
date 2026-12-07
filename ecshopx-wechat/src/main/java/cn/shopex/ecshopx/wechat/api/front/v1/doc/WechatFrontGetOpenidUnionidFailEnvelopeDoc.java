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
 * 仅 OpenAPI 文档；openid 与 unionid **失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**缺少appid** / **缺少code**（嵌入 **400**，无 code 键）—— 无 claims 且参数为 null/空串/\"0\"</li>
 *   <li>**当前公众号或小程序未绑定或已解绑，请重新授权**（嵌入 **400** + **业务码 400001**）——
 *       wechat_auth 查无该 appid 或 authorizer_appsecret 为空；或微信 jscode2session 返回业务错误</li>
 * </ul>
 */
@Schema(
		name = "WechatFrontGetOpenidUnionidFailEnvelope",
		description = "openid/unionid 失败信封（HTTP 200，data.status_code=400；绑定类失败带 code=400001）")
public class WechatFrontGetOpenidUnionidFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontGetOpenidUnionidFailDataDoc data;

	@Schema(name = "WechatFrontGetOpenidUnionidFailData")
	public static class WechatFrontGetOpenidUnionidFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "缺少code",
				allowableValues = {"缺少appid", "缺少code", "当前公众号或小程序未绑定或已解绑，请重新授权"})
		public String message;

		@Schema(
				description = "业务码（**仅绑定/微信业务错误分支出现，固定 400001**；参数缺失分支无此键）",
				example = "400001")
		public Integer code;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
