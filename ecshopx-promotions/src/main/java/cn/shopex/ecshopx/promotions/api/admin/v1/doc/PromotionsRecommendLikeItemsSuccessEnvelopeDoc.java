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
 * 仅 OpenAPI 文档；猜你喜欢商品成功信封（标准 ApiResult，RecommendLikeItemsService.getRecommendLikeItems）。
 * data 双形态：**is_all 假 → 恒 1 键 item_ids（已配置 SKU ID 数组，DB 自然序）**；
 * is_all 真 → 恒 2 键 total_count/list（**平台默认商品全量行**：item_id IN ids 且 is_default=true，
 * GoodsItemsListRowMapper.toRow + 库存/type_labels/多语言/enrichAll/药品增强，行复用 GoodsItemsListRow；无配置 → 0/[]）。
 * 副作用：无（只读 + 商品增强 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="recommendlike.list")。
 */
@Schema(name = "PromotionsRecommendLikeItemsSuccessEnvelope")
public class PromotionsRecommendLikeItemsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双形态：is_all 假 → {item_ids}；真 → {total_count,list}")
	public PromotionsRecommendLikeItemsDataDoc data;

	@Schema(name = "PromotionsRecommendLikeItemsData")
	public static class PromotionsRecommendLikeItemsDataDoc {

		@Schema(description = "【仅 is_all 假】已配置猜你喜欢 SKU ID 数组（null item_id 剔除；无配置 []）")
		public List<Long> item_ids;

		@Schema(description = "【仅 is_all 真】默认商品总数（Long）", example = "1")
		public Long total_count;

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsItemsListRow"),
				arraySchema = @Schema(description = "【仅 is_all 真】平台默认商品行数组（全量键见 GoodsItemsListRow；无数据 []）"))
		public List<Object> list;
	}
}