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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺商品行（listTopItemsForDistributor 7 键；pics 取 JSON 数组首图字符串，空 → 空串；created DESC 每店 10 条）。
 */
@Schema(name = "DistributionShopListItemRow")
public class DistributionShopListItemRowDoc {

	@Schema(description = "商品 id")
	public Long item_id;

	@Schema(description = "商品名")
	public String item_name;

	@Schema(description = "售价（分）")
	public Object price;

	@Schema(description = "市场价（分）")
	public Object market_price;

	@Schema(description = "库存")
	public Object store;

	@Schema(description = "店铺 id")
	public Long distributor_id;

	@Schema(description = "首图（pics JSON 首元素字符串；空 → 空串）")
	public String pics;
}
