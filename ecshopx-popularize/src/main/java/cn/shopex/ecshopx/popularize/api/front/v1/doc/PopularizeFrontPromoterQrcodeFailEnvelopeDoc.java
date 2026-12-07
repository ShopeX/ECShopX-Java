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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广员码失败信封（**HTTP 仍 200**，Dingo {@code {"data":{message,status_code}}}，无 code/msg 键）。
 *
 * <p>两类嵌入码：
 * <ul>
 *   <li>**400001** —— {@code BadRequestException("小程序未绑定，请重新绑定", 400001)}：
 *       claims.wxapp_appid 未绑定到该公司（类级 DINGO_400 把嵌入码直接作 status_code）</li>
 *   <li>**422** —— 微信侧 ResourceException：小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效 /
 *       小程序页面尚未发布或未通过审核（errcode 41030）/ 获取小程序码失败：响应为空 / 获取小程序码失败 /
 *       **微信 errmsg 原样透传**</li>
 * </ul>
 */
@Schema(
		name = "PopularizeFrontPromoterQrcodeFailEnvelope",
		description = "推广员码失败信封（HTTP 200，data.status_code=400001 或 422）")
public class PopularizeFrontPromoterQrcodeFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontPromoterQrcodeFailDataDoc data;

	@Schema(name = "PopularizeFrontPromoterQrcodeFailData")
	public static class PopularizeFrontPromoterQrcodeFailDataDoc {

		@Schema(
				description = "错误文案（小程序未绑定，请重新绑定 / 微信侧文案，见类注释）",
				example = "小程序未绑定，请重新绑定")
		public String message;

		@Schema(description = "嵌入状态码（400001 未绑定 / 422 微信侧失败；HTTP 仍为 200）", example = "400001")
		public Integer status_code;
	}
}