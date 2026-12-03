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
 * 仅 OpenAPI 文档；拼团 items 行（PromotionGroupsActivityAdminRowAssembler.toItemMap / syntheticLegacyItem，恒 6 键）。
 * 有 rel_goods 关联行 → 每行来自 PromotionGroupsRelGoods（act_price=activity_price 分、store=activity_store；文本 null → ""）；
 * 无关联行 → 恒 1 条合成旧版行（item_id=goods_id、act_price/store=活动主表值、三个文本键恒 ""）。数组恒非空。
 */
@Schema(name = "PromotionsGroupsDetailItemRow")
public class PromotionsGroupsDetailItemRowDoc {

	@Schema(description = "SKU item ID（合成行=活动 goods_id）", example = "101")
	public Long item_id;

	@Schema(description = "拼团活动价（分；rel.activity_price，合成行=活动 act_price）", example = "9900")
	public Long act_price;

	@Schema(description = "拼团库存（rel.activity_store，合成行=活动 store）", example = "100")
	public Long store;

	@Schema(description = "规格描述（null → \"\"；合成行恒 \"\"）", example = "红色 L")
	public String item_spec_desc;

	@Schema(description = "SKU 标题（null → \"\"；合成行恒 \"\"）", example = "口罩 红色 L")
	public String item_title;

	@Schema(description = "SKU 图片 URL（null → \"\"；合成行恒 \"\"）", example = "https://cdn.example.com/sku.jpg")
	public String item_pic;
}