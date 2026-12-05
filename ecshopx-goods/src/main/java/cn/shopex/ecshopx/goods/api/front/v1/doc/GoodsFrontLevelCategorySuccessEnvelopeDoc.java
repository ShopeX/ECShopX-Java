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
 * 仅 OpenAPI 文档；wxapp 指定等级分类列表成功信封（标准 ApiResult）。getWxappLevelCategoryList：
 * 推广 goodsMode=select 时要求 rebate=1 → 有效店铺+平台在售商品 → items_rel_cats 分类 → 顶级类目 id 集 → 平面列表（25 键 + 多语言）。
 * **category_level query 被接收但忽略**（签名 @SuppressWarnings unused）。只读。
 */
@Schema(name = "GoodsFrontLevelCategorySuccessEnvelope")
public class GoodsFrontLevelCategorySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "等级类目 data（2 固定键）")
	public GoodsFrontLevelCategoryData data;

	@Schema(name = "GoodsFrontLevelCategoryData", description = "在售商品关联顶级类目平面列表")
	public static class GoodsFrontLevelCategoryData {

		@Schema(description = "命中总数（COUNT；不分页全量）", example = "1")
		public Long total_count;

		@Schema(description = "顶级类目行列表（fromListEntity 25 平铺键；created DESC；无命中 []）")
		public java.util.List<GoodsFrontCategoryFlatRowDoc> list;
	}
}
