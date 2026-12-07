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
 * 仅 OpenAPI 文档；大转盘抽奖记录参数失败信封（**HTTP 仍 200**，Dingo {@code {"data":{message,status_code}}}）。
 *
 * <p>**同文案两种嵌入码**（服务内分别抛不同异常，类级 resource=DINGO / badRequest=DINGO_400）：
 * <ul>
 *   <li>错误，活动id必传 —— id 为 null/空白/字面 "0" → **ResourceException → 422**；
 *       id 可解析但 **≤0（负数）** → **BadRequestException → 400**</li>
 *   <li>活动ID格式错误 —— id 非 long → BadRequestException → **400**</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontLuckyDrawLogParamFailEnvelope",
		description = "大转盘抽奖记录参数失败信封（HTTP 200，data.status_code=400 或 422）")
public class PromotionsFrontLuckyDrawLogParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontLuckyDrawLogParamFailDataDoc data;

	@Schema(name = "PromotionsFrontLuckyDrawLogParamFailData")
	public static class PromotionsFrontLuckyDrawLogParamFailDataDoc {

		@Schema(description = "错误文案（错误，活动id必传 / 活动ID格式错误）", example = "错误，活动id必传")
		public String message;

		@Schema(
				description = "嵌入状态码（**422**：id 缺失/空白/\"0\"；**400**：id 非 long 或解析后 ≤0；HTTP 仍为 200）",
				example = "422")
		public Integer status_code;
	}
}