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
 * 仅 OpenAPI 文档；砍价分享码**无字段错误的参数失败**信封（**HTTP 仍 200**，{@code {"data":{message,status_code:422}}}，
 * **无 errors 键**）。由 {@code PromotionsFrontV1BadRequestFieldErrorsAdvice} 的 plain 分支产出。
 *
 * <p>可证文案：
 * <ul>
 *   <li>获取小程序码参数出错 —— claims.wxapp_appid 为空（控制器）</li>
 *   <li>参数非法 —— 服务兜底校验，或 **scene 超过 32 字符**（`uid={userId}&bid={bargainId}`）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontBargainFriendWxaCodeParamFailEnvelope",
		description = "砍价分享码参数失败信封（HTTP 200，data.status_code=422，无 errors）")
public class PromotionsFrontBargainFriendWxaCodeParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontBargainFriendWxaCodeParamFailDataDoc data;

	@Schema(name = "PromotionsFrontBargainFriendWxaCodeParamFailData")
	public static class PromotionsFrontBargainFriendWxaCodeParamFailDataDoc {

		@Schema(description = "错误文案（获取小程序码参数出错 / 参数非法）", example = "参数非法")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}