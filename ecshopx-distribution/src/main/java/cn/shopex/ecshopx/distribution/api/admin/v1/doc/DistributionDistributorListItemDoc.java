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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺列表行 itemList 元素（show_items≠0 时追加，DistributorShowItemsQueryService.appendItemListPerDistributor:76-86）。
 * 恒 6 键；仅 audit_status=approved、approve_status∈{onsale,offline_sale,only_show}、item_id=default_item_id 的主商品，
 * 按 created/item_id 倒序每店最多 10 条；pics 取首图。
 */
@Schema(name = "DistributionDistributorListItem", description = "店铺展示商品（恒 6 键）")
public class DistributionDistributorListItemDoc {

	@Schema(description = "商品 ID（itemId.intValue()，可空）", nullable = true, example = "1")
	public Integer item_id;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "销售价（单位分）", example = "1000")
	public Integer price;

	@Schema(description = "原价（单位分）", example = "2000")
	public Integer market_price;

	@Schema(description = "库存（可空）", nullable = true, example = "10")
	public Integer store;

	@Schema(description = "首图 URL（pics JSON 数组首元素；无则 \"\"）", example = "https://cdn.example.com/item.jpg")
	public String pics;
}