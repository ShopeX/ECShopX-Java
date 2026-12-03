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
 * 仅 OpenAPI 文档；plus_price_buy 的 gifts/giftsItemLists 分组元素（price + gift_item 数组）。
 * gifts.gift_item=赠品行（PromotionsMarketingInfoGift）；giftsItemLists.gift_item=赠品 SKU 行（GoodsItemsListRow + gift_num/without_return）。
 */
@Schema(name = "PromotionsMarketingInfoGiftGroup")
public class PromotionsMarketingInfoGiftGroupDoc {

	@Schema(description = "加价分组键（元字符串；0 桶为整数 0）", example = "0")
	public Object price;

	@Schema(description = "该价位的赠品数组（gifts 为赠品行 / giftsItemLists 为 SKU 行）", example = "[]")
	public java.util.List<Object> gift_item;

}
