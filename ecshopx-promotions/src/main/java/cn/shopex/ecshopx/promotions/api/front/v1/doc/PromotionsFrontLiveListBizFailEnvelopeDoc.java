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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；直播列表微信侧失败信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（{@code WxaLiveBroadcastHttpClient.fetchLiveInfoRoot}）：
 * 请求体序列化失败 / 微信接口返回无法解析 / **微信 errmsg 原样透传**（errcode≠0，缺省「微信直播接口错误」）/
 * WxErrorException 经 {@code WxJavaExceptions.toResource}（errmsg 或「微信接口调用失败」）。
 */
@Schema(
		name = "PromotionsFrontLiveListBizFailEnvelope",
		description = "直播列表微信侧失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontLiveListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontLiveListBizFailDataDoc data;

	@Schema(name = "PromotionsFrontLiveListBizFailData")
	public static class PromotionsFrontLiveListBizFailDataDoc {

		@Schema(
				description = "错误文案（请求体序列化失败 / 微信接口返回无法解析 / 微信 errmsg 动态透传）",
				example = "微信直播接口错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}