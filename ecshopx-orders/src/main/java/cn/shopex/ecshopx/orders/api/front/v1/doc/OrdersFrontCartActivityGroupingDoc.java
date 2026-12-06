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
import java.util.List;

/**
 * 仅 OpenAPI 文档；店铺块 activity_grouping 元素（恒 6 键 + full_minus/full_discount 条件 discount_fee）。
 * 证据：WxappH5DistributorCartPromotionService.computeTotals:613-627 — activity_name/activity_id/activity_tag=
 * promotion_tag/condition_rules/activity_type=marketing_type/cart_ids；仅满减/满折再写 discount_fee（分字符串，含 0）。
 */
@Schema(name = "OrdersFrontCartActivityGrouping", description = "活动分组（恒 6 键；满减/满折 +discount_fee）")
public class OrdersFrontCartActivityGroupingDoc {

	@Schema(description = "活动名", example = "满100减10")
	public String activity_name;

	@Schema(description = "活动 ID", example = "12")
	public Long activity_id;

	@Schema(description = "活动标签（promotions 行 promotion_tag，可 null）", example = "满减")
	public Object activity_tag;

	@Schema(description = "规则文案（promotions 行 condition_rules，可 null）", example = "消费满100元，减10元;")
	public Object condition_rules;

	@Schema(description = "活动类型（marketing_type）", example = "full_minus")
	public String activity_type;

	@Schema(description = "参与该活动的购物车行 ID 数组")
	public List<Long> cart_ids;

	@Schema(description = "分摊优惠合计（分字符串；**仅 full_minus/full_discount**，未达门槛 \"0\"）", example = "1000")
	public String discount_fee;
}