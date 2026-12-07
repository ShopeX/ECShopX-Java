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
 * 仅 OpenAPI 文档；PC 二维码**失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**小程序未绑定，请重新绑定**（嵌入 **400** + 业务码 **400001**）——
 *       authorizer appid 未绑定到该公司（BadRequestException 显式带 400001）</li>
 *   <li>**没有开通小程序**（嵌入 **422**）—— 公司 yykweishop 模板无授权 appid</li>
 *   <li>**小程序 AppId 无效** / **小程序码 page 无效** / **小程序码 scene 无效**（422）—— 调用前参数校验
 *       （**pages 传空串会命中 page 无效**）</li>
 *   <li>**获取小程序码失败：响应为空** / **获取小程序码失败**（422）</li>
 *   <li>**小程序页面尚未发布或未通过审核**（422）—— 微信 errcode=41030</li>
 *   <li>**微信 errmsg 原样**（422）—— 其它 errcode≠0</li>
 * </ul>
 */
@Schema(
		name = "WechatFrontPcQrcodeFailEnvelope",
		description = "PC 二维码失败信封（HTTP 200；未绑定 400+400001，其余 422）")
public class WechatFrontPcQrcodeFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontPcQrcodeFailDataDoc data;

	@Schema(name = "WechatFrontPcQrcodeFailData")
	public static class WechatFrontPcQrcodeFailDataDoc {

		@Schema(
				description = "错误文案（**微信 errmsg 分支为运行时原样文案**）",
				example = "小程序未绑定，请重新绑定",
				allowableValues = {
					"小程序未绑定，请重新绑定", "没有开通小程序", "小程序 AppId 无效",
					"小程序码 page 无效", "小程序码 scene 无效",
					"获取小程序码失败：响应为空", "获取小程序码失败", "小程序页面尚未发布或未通过审核"
				})
		public String message;

		@Schema(description = "业务码（**仅未绑定分支出现，固定 400001**）", example = "400001")
		public Integer code;

		@Schema(
				description = "嵌入状态码（未绑定 400；其余 422；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
