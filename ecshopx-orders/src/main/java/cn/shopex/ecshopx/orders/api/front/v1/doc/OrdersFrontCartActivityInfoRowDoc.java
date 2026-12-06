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
 * 仅 OpenAPI 文档；购物车行 activity_info 元素（会员价/限时特惠/满减分摊三来源并集）。
 * 证据：WxappH5CartMemberPriceEnrichmentService.memberPriceActivityInfo（恒 5 键：id=0/type=member_price/info=会员价/
 * rule=会员价直减N元或会员折扣优惠N/discount_fee=Long 分）；
 * WxappH5DistributorCartPromotionService.applyLimitedTimeSaleDiscountDesc（恒 5 键：type=limited_time_sale/id=seckill_id/
 * rule=限时优惠/info=活动名/discount_fee=分字符串）；
 * applyFullDiscount → appendActivityInfo（buildDiscountResult.discount_desc 恒 5 键拷贝 + discount_fee 覆写为分摊分字符串）。
 */
@Schema(name = "OrdersFrontCartActivityInfoRow", description = "行活动明细（恒 5 键 id/type/info/rule/discount_fee）")
public class OrdersFrontCartActivityInfoRowDoc {

	@Schema(description = "活动 ID（会员价恒 0；限时特惠=seckill_id；满减=marketing_id）", example = "0")
	public Object id;

	@Schema(description = "类型（member_price/limited_time_sale/full_minus/full_discount）", example = "member_price")
	public String type;

	@Schema(description = "活动名（会员价恒「会员价」；限时特惠/满减=marketing_name）", example = "会员价")
	public Object info;

	@Schema(description = "规则文案（会员价直减N元/会员折扣优惠N；限时特惠恒「限时优惠」；满减=消费满N元，减N元 等）", example = "会员价直减20.00")
	public Object rule;

	@Schema(description = "优惠金额（分；会员价 Long；限时特惠/满减分摊为字符串）", example = "2000")
	public Object discount_fee;
}