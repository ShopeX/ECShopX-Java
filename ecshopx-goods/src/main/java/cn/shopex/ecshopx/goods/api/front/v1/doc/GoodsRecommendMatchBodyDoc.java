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
 * 仅 OpenAPI 文档；匹配商品推荐请求体（@FlexibleBody Map；**body 优先**，query/form 首值仅补 body 缺键）。
 * main_item_ids/exclude_item_ids 支持：数组（元素 Long/字符串/{item_id|itemId} 对象）、CSV 串、单值；解析失败 → BadRequest 商品 ID 无效（DINGO_400 → 嵌入 400）。
 * distributor_id 上下文（resolveDistributorIdForMatch）：standard 缺失/0/非法 → empty；platform 缺失/0 → 0，>0 → empty；empty → data={items:[],total:0}。
 */
@Schema(name = "GoodsRecommendMatchBody", description = "匹配推荐请求（4 键）")
public class GoodsRecommendMatchBodyDoc {

	@Schema(description = "场景（必填：detail/cart/checkout/order_detail，大小写不敏感；非法 → 400 推荐展示设置不符合要求）", example = "detail")
	public String scene;

	@Schema(description = "店铺 id（standard 必填 >0；platform 须缺省/0；上下文无效 → 空结果不报错）", example = "9")
	public Object distributor_id;

	@Schema(description = "主商品 id（数组/CSV 串/单值/{item_id} 对象数组；去重保序 >0；非法 → 400 商品 ID 无效；空 → 空结果）", example = "[101]")
	public Object main_item_ids;

	@Schema(description = "排除商品 id（同 main_item_ids 解析；按 goods_id 排除）", example = "[102]")
	public Object exclude_item_ids;
}
