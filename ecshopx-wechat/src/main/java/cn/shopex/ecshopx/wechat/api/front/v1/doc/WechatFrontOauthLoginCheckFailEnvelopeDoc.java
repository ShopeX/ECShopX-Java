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
 * 仅 OpenAPI 文档；oauth 登录校验**失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**缺少参数，登录失败！**（嵌入 **422**）—— appid 为 null/空串/\"0\"</li>
 *   <li>**当前公众号或小程序未绑定或已解绑，请重新授权**（嵌入 **400** + 业务码 **400001**）——
 *       code 键缺失/为 null/trim 后空；appid 查无或密钥空白；微信 jscode2session 业务错误</li>
 *   <li>**小程序信息错误，请联系供应商！**（嵌入 **400** + **400001**）—— jscode2session 未返回 openid</li>
 *   <li>**授权失败**（嵌入 **422**）—— Redis 授权码键不存在或 JSON 解析失败</li>
 *   <li>**授权码已过期**（嵌入 **422**）—— 已过 exp</li>
 *   <li>**授权码已被使用**（嵌入 **422**）—— Redis 状态不是 0（待扫码）</li>
 * </ul>
 *
 * <p>**无 unionid / 无会员关联不报错**，返回 status=false。
 */
@Schema(
		name = "WechatFrontOauthLoginCheckFailEnvelope",
		description = "oauth 登录校验失败信封（HTTP 200；绑定/微信类 400+400001，其余 422）")
public class WechatFrontOauthLoginCheckFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontOauthLoginCheckFailDataDoc data;

	@Schema(name = "WechatFrontOauthLoginCheckFailData")
	public static class WechatFrontOauthLoginCheckFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "缺少参数，登录失败！",
				allowableValues = {
					"缺少参数，登录失败！", "当前公众号或小程序未绑定或已解绑，请重新授权",
					"小程序信息错误，请联系供应商！", "授权失败", "授权码已过期", "授权码已被使用"
				})
		public String message;

		@Schema(description = "业务码（**仅 400 分支出现，固定 400001**）", example = "400001")
		public Integer code;

		@Schema(
				description = "嵌入状态码（绑定/微信类 400；其余 422；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
