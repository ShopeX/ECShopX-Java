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
 * 仅 OpenAPI 文档；推广码 PNG 业务失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code dingoStyleError(msg, embedded ?? 422)} → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（{@code WxaUnlimitedQrcodeClient.getUnlimitedCodeBytes}）：
 * 小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效 /
 * 小程序页面尚未发布或未通过审核（微信 errcode 41030）/ 获取小程序码失败：响应为空 / 获取小程序码失败 /
 * **微信 errmsg 原样透传**（WxErrorException 经 {@code WxJavaExceptions.toResource}，缺省「微信接口调用失败」）。
 */
@Schema(
		name = "PopularizeFrontQrcodePngBizFailEnvelope",
		description = "推广码 PNG 业务失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontQrcodePngBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontQrcodePngBizFailDataDoc data;

	@Schema(name = "PopularizeFrontQrcodePngBizFailData")
	public static class PopularizeFrontQrcodePngBizFailDataDoc {

		@Schema(
				description = "错误文案（见类注释；微信 errmsg 为动态透传）",
				example = "小程序页面尚未发布或未通过审核")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}