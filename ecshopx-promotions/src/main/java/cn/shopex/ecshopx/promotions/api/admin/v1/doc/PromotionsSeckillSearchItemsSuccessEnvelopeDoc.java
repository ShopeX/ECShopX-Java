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
import java.util.List;

/**
 * 仅 OpenAPI 文档；搜索商品（秒杀选品）成功信封（标准 ApiResult，SeckillActivityController.searchItems）。
 * data 双形态：正常 → 恒 1 键 list={validItems,invalidItems}（**逐 SKU 跨活动 guard 冲突的行归 invalidItems**，
 * 行复用 GoodsItemsListRow：toRow + 库存/type_labels/多语言/enrichAll）；
 * 端口早退（merchant 无店铺/交集空等）→ 恒 2 键 {list:[],total_count:0}。
 * 副作用：无（只读 + 逐行 guard 查询）；GET 不触发 @ShopLog。@Activated(routeAlias="Promotions.seckill.search.item.list")。
 */
@Schema(name = "PromotionsSeckillSearchItemsSuccessEnvelope")
public class PromotionsSeckillSearchItemsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双形态：{list:{validItems,invalidItems}} / 早退 {list:[],total_count:0}")
	public PromotionsSeckillSearchItemsDataDoc data;

	@Schema(name = "PromotionsSeckillSearchItemsData")
	public static class PromotionsSeckillSearchItemsDataDoc {

		@Schema(description = "分组结果（正常为 {validItems,invalidItems} 对象；早退为 []）")
		public PromotionsSeckillSearchItemsGroupDoc list;

		@Schema(description = "【仅早退形态】恒 0", example = "0")
		public Integer total_count;
	}

	@Schema(name = "PromotionsSeckillSearchItemsGroup")
	public static class PromotionsSeckillSearchItemsGroupDoc {

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsItemsListRow"),
				arraySchema = @Schema(description = "可参加秒杀的商品行（guard 通过或 item_id 无效行；全量键见 GoodsItemsListRow）"))
		public List<Object> validItems;

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsItemsListRow"),
				arraySchema = @Schema(description = "冲突商品行（同时段团购/秒杀/砍价/限购/组合或 marketing_type 冲突；行结构同 validItems）"))
		public List<Object> invalidItems;
	}
}