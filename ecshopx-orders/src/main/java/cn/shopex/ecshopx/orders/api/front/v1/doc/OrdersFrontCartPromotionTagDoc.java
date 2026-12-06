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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；购物车行 promotion_activity 元素（恒 6 条件键）。
 * 证据：GoodsItemsListPromotionEnrichmentService.tagToMap:383-403 — promotion_id/activity_price/start_time/end_time/item_id
 * 各自非 null 才写入；tag_type 恒在。仅非 distributor/pointsmall 分支（drug 等）聚合器 enrich 写入。
 */
@Schema(name = "OrdersFrontCartPromotionTag", description = "促销标签（tag_type 恒在；其余 5 键非 null 才出现）")
public class OrdersFrontCartPromotionTagDoc {

	@Schema(description = "促销 ID（非 null 才出现）", example = "12")
	public Long promotion_id;

	@Schema(description = "标签类型（full_discount/full_minus/full_gift/self_select/plus_price_buy/member_preference/single_group/normal/limited_time_sale）", example = "limited_time_sale")
	public String tag_type;

	@Schema(description = "活动价（分；非 null 才出现）", example = "8000")
	public Long activity_price;

	@Schema(description = "开始时间（Unix 秒；非 null 才出现）", example = "1765332000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒；非 null 才出现）", example = "1765339200")
	public Integer end_time;

	@Schema(description = "SKU ID（非 null 才出现）", example = "1001")
	public Long item_id;
}