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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；店铺块 plus_buy_activity 元素（恒 4 键 + Redis 勾选条件 plus_item）。
 * 证据：MarketingActivityApplyRulesService.buildPlusPriceBuyResult:202-204（discount_desc/activity_id/plus_buy_items）
 * + WxappH5DistributorCartPromotionService.computeTotals:697-712（activity_item_ids；Redis PlusBuyCart 勾选 ID 命中
 * plus_buy_items → plus_item=该换购品行，且关联行 marketing_type 覆写 plus_price_buy）。
 * plus_buy_items：动态键 Map（key=换购 SKU item_id 字符串；value=赠品实体 16 键+plus_price+去富化 SKU 行合并）。
 */
@Schema(name = "OrdersFrontCartPlusBuyActivity", description = "加价购活动（恒 4 键；Redis 勾选命中 +plus_item）")
public class OrdersFrontCartPlusBuyActivityDoc {

	@Schema(description = "优惠说明（恒 7 键：type=plus_price_buy/id/rule/info/discount_fee=0/max_limit=join_limit/plus_price 元字符串）")
	public OrdersFrontCartPlusBuyDiscountDescDoc discount_desc;

	@Schema(description = "活动 ID（未达门槛/无换购品 → 0，此时整条不入列表）", example = "13")
	public Long activity_id;

	@Schema(description = "换购品动态键 Map（key=SKU item_id 字符串；value=赠品实体+plus_price+SKU 行合并；样例见 example）",
			example = "{\"1003\":{\"id\":2,\"marketing_id\":13,\"company_id\":38,\"item_id\":1003,\"item_type\":\"normal\",\"item_name\":\"换购品\",\"price\":100,\"store\":20,\"gift_num\":1,\"pics\":[\"https://cdn.example.com/c.jpg\"],\"without_return\":false,\"condition_type\":\"totalfee\",\"filter_full\":\"100.00\",\"item_spec_desc\":\"\",\"created\":1764892800,\"updated\":1764892800,\"plus_price\":100,\"approve_status\":\"onsale\",\"market_price\":1000,\"itemName\":\"换购品\"}}")
	public Map<String, OrdersFrontCartPlusBuyItemDoc> plus_buy_items;

	@Schema(description = "勾选主品 item_id 数组")
	public List<Long> activity_item_ids;

	@Schema(description = "已勾选换购品（**条件**：Redis PlusBuyCart 勾选 ID 命中 plus_buy_items；同 value 行）", example = "")
	public OrdersFrontCartPlusBuyItemDoc plus_item;

	@Schema(name = "OrdersFrontCartPlusBuyDiscountDesc", description = "加价购 discount_desc（恒 7 键）")
	public static class OrdersFrontCartPlusBuyDiscountDescDoc {

		@Schema(description = "恒 plus_price_buy", example = "plus_price_buy")
		public String type;

		@Schema(description = "活动 ID", example = "13")
		public Long id;

		@Schema(description = "规则文案（消费满N元/N件，加价N元换购商品；未达门槛 \"\"）", example = "消费满100元，加价1元换购商品")
		public String rule;

		@Schema(description = "活动名", example = "满100加价购")
		public Object info;

		@Schema(description = "恒 0", example = "0")
		public Integer discount_fee;

		@Schema(description = "参与上限（join_limit 原值）", example = "0")
		public Integer max_limit;

		@Schema(description = "加价金额（元字符串；未达门槛 \"0\"）", example = "1")
		public String plus_price;
	}

	@Schema(name = "OrdersFrontCartPlusBuyItem", allOf = {OrdersFrontCartGiftActivityDoc.OrdersFrontCartGiftItemDoc.class},
			description = "换购品行（同赠品行合并结构 + plus_price；无 original_gift_num）")
	public static class OrdersFrontCartPlusBuyItemDoc {

		@Schema(description = "加价金额（分；marketing_gift_items.price，null → 0）", example = "100")
		public Integer plus_price;
	}
}