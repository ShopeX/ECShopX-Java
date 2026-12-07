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
 * 仅 OpenAPI 文档；满促商品业务失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案：
 * <ul>
 *   <li>活动已失效 —— marketing_id 缺失/非正/解析失败（控制器 i18n {@code promotions.marketing.activity_expired}），
 *       或活动行查无（服务内硬编码同文案）</li>
 *   <li>您不在该活动适用人群内 —— {@code MemberCrowdMatcher.matchesFullCrowdActivity} 不通过（服务内硬编码）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontMarketingItemListBizFailEnvelope",
		description = "满促商品业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontMarketingItemListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontMarketingItemListBizFailDataDoc data;

	@Schema(name = "PromotionsFrontMarketingItemListBizFailData")
	public static class PromotionsFrontMarketingItemListBizFailDataDoc {

		@Schema(description = "错误文案（活动已失效 / 您不在该活动适用人群内）", example = "活动已失效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}