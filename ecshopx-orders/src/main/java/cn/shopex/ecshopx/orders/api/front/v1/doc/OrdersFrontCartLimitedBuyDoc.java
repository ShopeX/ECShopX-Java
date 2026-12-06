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
 * 仅 OpenAPI 文档；购物车行 limitedBuy（恒 8 键）。
 * 证据：WxappH5DistributorCartPromotionService.attachLimitedBuyOnCartLine:392-400 —
 * activity_id=info.limit_id；marketing_type 恒 limited_buy；marketing_name=info.limit_name；
 * limit_total=rule.limit；limit_buy=limit_total-已购；buy=已购；rule=限购规则 Map（limit/day 等 DB JSON 原值+limit 覆写）；
 * promotion_tag 恒「限购商品」。触发条件：limited_buy 活动且行 shop_type≠shop_offline 且会员等级命中。
 */
@Schema(name = "OrdersFrontCartLimitedBuy", description = "行限购活动（恒 8 键）")
public class OrdersFrontCartLimitedBuyDoc {

	@Schema(description = "限购活动 ID", example = "3")
	public Object activity_id;

	@Schema(description = "恒 limited_buy", example = "limited_buy")
	public String marketing_type;

	@Schema(description = "限购活动名", example = "双12限购")
	public Object marketing_name;

	@Schema(description = "限购总数", example = "5")
	public Object limit_total;

	@Schema(description = "剩余可购数", example = "3")
	public Long limit_buy;

	@Schema(description = "已购数", example = "2")
	public Long buy;

	@Schema(description = "限购规则（DB rule JSON Map + limit 覆写；day=周期限购天数，0=活动期）", example = "{\"limit\":5,\"day\":0}")
	public Object rule;

	@Schema(description = "恒「限购商品」", example = "限购商品")
	public String promotion_tag;
}