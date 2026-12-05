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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品价格库存白名单投影（PRICE_STORE_WHITELIST 10 键：item_id/price/market_price/cost_price/member_price/act_price/activity_price/vip_price/svip_price/store；containsKey 才输出）。
 * 同一白名单亦投影 spec_items 每行（多规格 SKU）。item_id 恒在；其余键随活动/normal 分支与会员态条件出现。
 */
@Schema(name = "GoodsFrontPriceStoreRow", description = "价格库存白名单行（10 键按 containsKey 条件输出）")
public class GoodsFrontPriceStoreRowDoc {

	@Schema(description = "商品 SKU id（恒在；非法/详情空时整个 data 仅 {item_id:0}）", example = "101")
	public Long item_id;

	@Schema(description = "销售价（分；活动/normal 分支覆写后值）", example = "9000")
	public Long price;

	@Schema(description = "市场价（分）", example = "12000")
	public Long market_price;

	@Schema(description = "成本价（分）", example = "8000")
	public Long cost_price;

	@Schema(description = "会员价（分；条件：normal 分支登录会员）", example = "9000")
	public Long member_price;

	@Schema(description = "活动价（分；条件：活动分支写入）", example = "8800")
	public Long act_price;

	@Schema(description = "活动价（分；条件：活动分支/详情标签）", example = "8800")
	public Long activity_price;

	@Schema(description = "VIP 价（分；条件：normal 分支 VIP 等级）", example = "8900")
	public Long vip_price;

	@Schema(description = "SVIP 价（分；条件：normal 分支 SVIP 等级）", example = "8800")
	public Long svip_price;

	@Schema(description = "库存（item_total_store 优先；拼团取 min；standard 云店合并可售；isShopScreen=1 加物流仓）", example = "50")
	public Long store;
}
