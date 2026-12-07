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
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；直播列表参数失败信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * + {@code PromotionsFrontV1BadRequestFieldErrorsAdvice} → {@code {"data":{message[,errors],status_code:400}}}）。
 *
 * <p>两类形态：
 * <ul>
 *   <li>**无 errors**：authorizer appid 解析不到 → message「请在微信小程序中使用微信直播功能」</li>
 *   <li>**带 errors**：page/page_size 校验失败 → message「未传必填参数」，
 *       errors 为 {@code {"page":["validation.required|validation.integer|validation.min.numeric"]}} 或
 *       {@code {"page_size":["validation.required|validation.integer|validation.min.numeric|validation.max.numeric"]}}
 *       （page_size **上限 20**）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontLiveListParamFailEnvelope",
		description = "直播列表参数失败信封（HTTP 200，data.status_code=400；分页校验失败时带 errors）")
public class PromotionsFrontLiveListParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontLiveListParamFailDataDoc data;

	@Schema(name = "PromotionsFrontLiveListParamFailData")
	public static class PromotionsFrontLiveListParamFailDataDoc {

		@Schema(
				description = "错误文案（请在微信小程序中使用微信直播功能 / 未传必填参数）",
				example = "未传必填参数")
		public String message;

		@Schema(
				description =
						"字段错误映射（**条件键**：仅分页校验失败时出现）。"
								+ "样例 {\"page_size\":[\"validation.max.numeric\"]}",
				example = "{\"page_size\":[\"validation.max.numeric\"]}")
		public Map<String, List<String>> errors;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}