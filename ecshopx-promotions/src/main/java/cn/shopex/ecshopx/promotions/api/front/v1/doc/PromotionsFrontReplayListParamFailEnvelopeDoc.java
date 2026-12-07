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
 * 仅 OpenAPI 文档；回放列表参数失败信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * + promotions front advice → {@code {"data":{message[,errors],status_code:400}}}）。
 *
 * <p>三类文案：
 * <ul>
 *   <li>请在微信小程序中使用微信直播功能 —— authorizer appid 解析不到（**无 errors**）</li>
 *   <li>未传必填参数 —— page/page_size 校验失败（**带 errors**：validation.required /
 *       validation.integer / validation.min.numeric / page_size 的 validation.max.numeric，上限 20）</li>
 *   <li>未传直播间ID必填参数 —— room_id 缺失/空白/非 long/解析为 0（**无 errors**）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontReplayListParamFailEnvelope",
		description = "回放列表参数失败信封（HTTP 200，data.status_code=400；分页校验失败时带 errors）")
public class PromotionsFrontReplayListParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontReplayListParamFailDataDoc data;

	@Schema(name = "PromotionsFrontReplayListParamFailData")
	public static class PromotionsFrontReplayListParamFailDataDoc {

		@Schema(
				description =
						"错误文案（请在微信小程序中使用微信直播功能 / 未传必填参数 / 未传直播间ID必填参数）",
				example = "未传直播间ID必填参数")
		public String message;

		@Schema(
				description =
						"字段错误映射（**条件键**：仅 page/page_size 校验失败时出现）。"
								+ "样例 {\"page_size\":[\"validation.max.numeric\"]}",
				example = "{\"page_size\":[\"validation.max.numeric\"]}")
		public Map<String, List<String>> errors;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}