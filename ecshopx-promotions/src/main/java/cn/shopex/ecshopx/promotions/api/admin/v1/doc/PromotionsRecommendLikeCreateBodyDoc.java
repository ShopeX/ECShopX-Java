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
 * 仅 OpenAPI 文档；添加猜你喜欢请求体（POST /recommendlike，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 RecommendLikeController.createRecommendLike + RecommendLikeCreateService.createRecommendLike。
 * items 须**非空数组**（缺失/空 → 422「请选择商品」；非数组 → 422「items必须是数组」；元素非对象 → 422「商品数据格式错误」）。
 * **既有不在本次请求中的商品数 + 本次行数 >30 → 422「不能超过30件商品」**；同 item_id 已存在 → 更新（upsert）。
 */
@Schema(name = "PromotionsRecommendLikeCreateBody")
public class PromotionsRecommendLikeCreateBodyDoc {

	@Schema(description = "商品行数组（**必填非空**；每行 item_id 必填可解析 Long（缺失/非法 → 422「商品id不能为空」）、"
			+ "sort 必填可解析 Integer **允许 0**（缺失 → 422「排序不能为空」；非法 → 422「排序格式错误」；**0 不落库**）、"
			+ "distributor_id 可选（≠0 才落库）；行内其余键原样回显不落库）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<PromotionsRecommendLikeCreateItemDoc> items;

	@Schema(name = "PromotionsRecommendLikeCreateItem", description = "猜你喜欢商品行")
	public static class PromotionsRecommendLikeCreateItemDoc {

		@Schema(description = "SKU 商品 ID（必填可解析 Long；0 值通过校验但不落 item_id 列）", example = "101",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object item_id;

		@Schema(description = "排序（必填可解析 Integer，允许 0 与负数；0 不写 sort 列）", example = "1",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object sort;

		@Schema(description = "店铺 ID（可选宽松解析回退 0；≠0 才写 distributor_id 列）", example = "0")
		public Object distributor_id;
	}
}