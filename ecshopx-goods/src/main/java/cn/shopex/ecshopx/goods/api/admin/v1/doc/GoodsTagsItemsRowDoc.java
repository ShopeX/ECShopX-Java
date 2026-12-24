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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；标签关联商品行。
 * 证据：{@code ItemsTagsQueryService.getTagItems}——items_rel_tags 分页顺序（关联 id 升序）逐行回 items 展示字段；
 * 商品已删除/他司时保留 item_id 占位，其余字段 null、pics=[]。
 */
@Schema(name = "GoodsTagsItemsRow", description = "标签关联商品行（关联顺序；商品不存在时占位）")
public class GoodsTagsItemsRowDoc {

	@Schema(description = "商品 ID（SKU，items_rel_tags.item_id）", example = "101")
	public Long item_id;

	@Schema(description = "SPU ID（商品不存在时 null）", example = "55", nullable = true)
	public Long goods_id;

	@Schema(description = "商品名称（商品不存在时 null）", example = "示例商品", nullable = true)
	public String item_name;

	@Schema(description = "商品编号（商品不存在时 null）", nullable = true)
	public String item_bn;

	@Schema(description = "SPU 编号（商品不存在时 null）", nullable = true)
	public String goods_bn;

	@Schema(description = "商品图（JSON 数组解析；空/商品不存在时 []）")
	public List<String> pics;

	@Schema(description = "销售价（分；商品不存在时 null）", example = "19900", nullable = true)
	public Integer price;

	@Schema(description = "市场价（分；商品不存在时 null）", nullable = true)
	public Integer market_price;

	@Schema(description = "库存（商品不存在时 null）", nullable = true)
	public Integer store;

	@Schema(description = "上下架状态（商品不存在时 null）", example = "onsale", nullable = true)
	public String approve_status;

	@Schema(description = "店铺 ID（商品不存在时 null）", nullable = true)
	public Integer distributor_id;

	@Schema(description = "创建时间（Unix 秒；商品不存在时 null）", nullable = true)
	public Integer created;
}
