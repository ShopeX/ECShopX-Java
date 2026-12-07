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
 * 仅 OpenAPI 文档；邀请码 PNG 业务失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code dingoStyleError(msg, embedded ?? 422)} → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（{@code WxaUnlimitedQrcodeClient.getUnlimitedCodeBytes}）：
 * <ul>
 *   <li>小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效（入参兜底校验）</li>
 *   <li>小程序页面尚未发布或未通过审核（微信 errcode 41030，异常与 JSON 两条路径同文案）</li>
 *   <li>获取小程序码失败：响应为空（微信返回 0 字节）</li>
 *   <li>获取小程序码失败（返回体是 JSON 但无法解析）</li>
 *   <li>**微信 errmsg 原样透传**（JSON errcode≠0 时取 errmsg，缺省「获取小程序码失败」）；
 *       WxErrorException 走 {@code WxJavaExceptions.toResource} → errmsg 或「微信接口调用失败」</li>
 * </ul>
 */
@Schema(
		name = "PopularizeFrontNewQrcodePngBizFailEnvelope",
		description = "邀请码 PNG 业务失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontNewQrcodePngBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontNewQrcodePngBizFailDataDoc data;

	@Schema(name = "PopularizeFrontNewQrcodePngBizFailData")
	public static class PopularizeFrontNewQrcodePngBizFailDataDoc {

		@Schema(
				description = "错误文案（见类注释；微信 errmsg 为动态透传）",
				example = "小程序页面尚未发布或未通过审核")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}