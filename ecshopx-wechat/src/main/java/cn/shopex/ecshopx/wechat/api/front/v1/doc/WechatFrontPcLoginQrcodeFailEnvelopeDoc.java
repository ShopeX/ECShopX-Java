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
 * 仅 OpenAPI 文档；PC 登录二维码**失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <ul>
 *   <li>**没有开通小程序** —— 公司 yykweishop 模板无授权 appid</li>
 *   <li>**小程序 AppId 无效** / **小程序码 page 无效** / **小程序码 scene 无效** —— 调用前参数校验</li>
 *   <li>**获取小程序码失败：响应为空** / **获取小程序码失败** —— 微信返回空或 JSON 解析失败</li>
 *   <li>**小程序页面尚未发布或未通过审核** —— 微信 errcode=41030</li>
 *   <li>**微信 errmsg 原样** —— 其它 errcode≠0 时透传微信文案</li>
 * </ul>
 */
@Schema(
		name = "WechatFrontPcLoginQrcodeFailEnvelope",
		description = "PC 登录二维码失败信封（HTTP 200，data.status_code=422）")
public class WechatFrontPcLoginQrcodeFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontPcLoginQrcodeFailDataDoc data;

	@Schema(name = "WechatFrontPcLoginQrcodeFailData")
	public static class WechatFrontPcLoginQrcodeFailDataDoc {

		@Schema(
				description = "错误文案（**微信 errmsg 分支为运行时原样文案**）",
				example = "没有开通小程序",
				allowableValues = {
					"没有开通小程序", "小程序 AppId 无效", "小程序码 page 无效", "小程序码 scene 无效",
					"获取小程序码失败：响应为空", "获取小程序码失败", "小程序页面尚未发布或未通过审核"
				})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
