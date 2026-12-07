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
 * 仅 OpenAPI 文档；C 端猜你喜欢**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>唯一可证文案：**distributor_id格式错误**（控制器内硬编码，非 i18n）。
 * 触发：distributor_id 非空白但 {@code Long.parseLong} 失败。
 *
 * <p>**注意**：distributor_id **不走上层数字宽松解析**（与 page/pageSize 不同），
 * 空白/缺失 → 0（不报错）；负数可解析 → 走平台分支（`!=0` 但 JOIN 条件为 distributor_id=负数，
 * 仅 standard 模型下会 INNER JOIN 从而查无）。
 */
@Schema(
		name = "PromotionsFrontRecommendLikeParamFailEnvelope",
		description = "C 端猜你喜欢参数失败信封（HTTP 200，data.status_code=400）")
public class PromotionsFrontRecommendLikeParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontRecommendLikeParamFailDataDoc data;

	@Schema(name = "PromotionsFrontRecommendLikeParamFailData")
	public static class PromotionsFrontRecommendLikeParamFailDataDoc {

		@Schema(description = "错误文案，固定「distributor_id格式错误」", example = "distributor_id格式错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}