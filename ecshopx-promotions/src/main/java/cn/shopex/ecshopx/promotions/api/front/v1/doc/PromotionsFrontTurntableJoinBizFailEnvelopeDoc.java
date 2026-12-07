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
 * 仅 OpenAPI 文档；参与大转盘（GET 兼容）**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（i18n，默认 zh_CN）：
 * <ul>
 *   <li>错误，活动不存在或id错误 —— 按 id+company_id 查无活动（{@code ResourceException}）；
 *       或流水线中记录/活动丢失。**与参数侧同文案的 400 分支不同码**</li>
 *   <li>奖项数据格式错误 —— prize_data 为空/非法 JSON/空数组、缺少谢谢惠顾奖项，或奖项字段序列化失败</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontTurntableJoinBizFailEnvelope",
		description = "参与大转盘业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontTurntableJoinBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontTurntableJoinBizFailDataDoc data;

	@Schema(name = "PromotionsFrontTurntableJoinBizFailData")
	public static class PromotionsFrontTurntableJoinBizFailDataDoc {

		@Schema(
				description = "错误文案（错误，活动不存在或id错误 / 奖项数据格式错误）",
				example = "错误，活动不存在或id错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}