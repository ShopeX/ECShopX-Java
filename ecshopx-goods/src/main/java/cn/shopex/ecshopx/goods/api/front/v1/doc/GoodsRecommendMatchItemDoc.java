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
 * 仅 OpenAPI 文档；匹配推荐商品行（GoodsRecommendMatchService.toItemView 10 固定键 + applyForRows 会员价条件键 member_price/member_grade_name/动态 {lv_type}_price）。
 * 可售过滤（无货/下架剔除）；exclude 按 goods_id；同 SPU 去重；场景配置 sort/limit 截断。
 */
@Schema(name = "GoodsRecommendMatchItem", description = "推荐商品行（10 固定键 + 会员价条件键）")
public class GoodsRecommendMatchItemDoc {

	@Schema(description = "推荐 SKU id", example = "201")
	public Long item_id;

	@Schema(description = "商品名（多语言/会员价服务覆盖）", example = "推荐商品")
	public String item_name;

	@Schema(description = "销售价（分；店铺行价优先）", example = "9000")
	public Integer price;

	@Schema(description = "市场价（分；null → 0）", example = "12000")
	public Integer market_price;

	@Schema(description = "销量（店铺行优先）", example = "5")
	public Integer sales;

	@Schema(description = "首图 URL（pics 首元素）", nullable = true)
	public String pics;

	@Schema(description = "商品归属店铺 id（DB 原样，可 null）", example = "0", nullable = true)
	public Integer distributor_id;

	@Schema(description = "商品状态", example = "onsale")
	public String approve_status;

	@Schema(description = "库存（默认 SKU/多 SKU 最大值/店铺库存解析）", example = "50")
	public Integer store;

	@Schema(description = "命中的主商品 id", example = "101")
	public Long matched_main_item_id;

	@Schema(description = "商品 URL 别名（条件输出：当前或默认 SKU 非空时下发，未设置不下发该键）", example = "openmove")
	public String url_key;

	@Schema(description = "会员价（分；条件：登录会员等级折扣/自定义价；applyForRows 追加）", example = "8500")
	public Long member_price;

	@Schema(description = "会员等级名（条件：登录会员有等级）", example = "VIP1")
	public String member_grade_name;
}
