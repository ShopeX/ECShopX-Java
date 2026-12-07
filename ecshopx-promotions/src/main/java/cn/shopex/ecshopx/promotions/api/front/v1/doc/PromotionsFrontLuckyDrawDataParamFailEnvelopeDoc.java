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
 * 仅 OpenAPI 文档；大转盘活动数据参数失败信封（**HTTP 仍 200**，类级
 * {@code @DingoResponse(badRequest = DINGO_400)} → {@code dingoStyleError(msg, embedded ?? 400)}
 * → {@code {"data":{message,status_code:400}}}，无 code/msg 键）。
 *
 * <p>可证文案（i18n，默认 zh_CN）：
 * <ul>
 *   <li>错误，活动id必传 —— id 缺失/空白/字面 "0"</li>
 *   <li>活动ID格式错误 —— id 非 long</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontLuckyDrawDataParamFailEnvelope",
		description = "大转盘活动数据参数失败信封（HTTP 200，data.status_code=400）")
public class PromotionsFrontLuckyDrawDataParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontLuckyDrawDataParamFailDataDoc data;

	@Schema(name = "PromotionsFrontLuckyDrawDataParamFailData")
	public static class PromotionsFrontLuckyDrawDataParamFailDataDoc {

		@Schema(description = "错误文案（错误，活动id必传 / 活动ID格式错误）", example = "错误，活动id必传")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}