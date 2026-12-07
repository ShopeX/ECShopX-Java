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
 * 仅 OpenAPI 文档；小程序 URL Scheme **失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**小程序页面路径必填** / **进入小程序时的query必填** / **请填写正确的小程序版本**（嵌入 **422**）</li>
 *   <li>**没有绑定小程序**（嵌入 **422**）—— yykweishop 授权 appid 缺失或未绑定</li>
 *   <li>**当前公众号或小程序未绑定或已解绑，请重新授权**（嵌入 **400** + **400001**）——
 *       微信调用异常/响应空/JSON 非法/反序列化失败</li>
 *   <li>**微信 errmsg 原样**（嵌入 **400** + **400001**）—— errcode≠0；errmsg 空时用
 *       **「生成小程序 URL Scheme 失败」**</li>
 * </ul>
 */
@Schema(
		name = "WechatFrontWxaUrlSchemaFailEnvelope",
		description = "小程序 URL Scheme 失败信封（HTTP 200；参数/绑定 422，微信类 400+400001）")
public class WechatFrontWxaUrlSchemaFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontWxaUrlSchemaFailDataDoc data;

	@Schema(name = "WechatFrontWxaUrlSchemaFailData")
	public static class WechatFrontWxaUrlSchemaFailDataDoc {

		@Schema(
				description = "错误文案（**微信 errmsg 分支为运行时原样文案**）",
				example = "小程序页面路径必填",
				allowableValues = {
					"小程序页面路径必填", "进入小程序时的query必填", "请填写正确的小程序版本",
					"没有绑定小程序", "当前公众号或小程序未绑定或已解绑，请重新授权", "生成小程序 URL Scheme 失败"
				})
		public String message;

		@Schema(description = "业务码（**仅微信类分支出现，固定 400001**）", example = "400001")
		public Integer code;

		@Schema(
				description = "嵌入状态码（参数/绑定 422；微信类 400；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
