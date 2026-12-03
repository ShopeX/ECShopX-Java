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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；猜你喜欢行 promotion_activity 元素（GoodsItemsListPromotionEnrichmentService.tagToMap，
 * 2 恒键 tag_type + 4 条件键（非 null 才出）：promotion_id/activity_price/start_time/end_time/item_id）。
 * 跨境税调整时末元素 activity_price 被覆写为含税价。
 */
@Schema(name = "PromotionsRecommendLikePromotionTag")
public class PromotionsRecommendLikePromotionTagDoc {

	@Schema(description = "促销标签类型（full_discount/full_minus/full_gift/self_select/plus_price_buy/member_preference/limited_time_sale/single_group 等）",
			example = "limited_time_sale")
	public String tag_type;

	@Schema(description = "【非 null 才出】促销活动 ID", example = "1")
	public Long promotion_id;

	@Schema(description = "【非 null 才出】活动价（分；跨境末元素为含税价）", example = "9000")
	public Long activity_price;

	@Schema(description = "【非 null 才出】活动开始（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "【非 null 才出】活动结束（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "【非 null 才出】标签关联 SKU ID", example = "101")
	public Long item_id;
}