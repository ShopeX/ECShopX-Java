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
 * 仅 OpenAPI 文档；小店上架分类成功信封（标准 ApiResult）。getWxappShopShelvesCategoryList：
 * 推广范围 user 取 shop_user_id（正 Long）否则登录会员；goodsMode=all 全部推广商品否则 require rebate=1 → 上架货品 → 关联分类顶级 id（空则不限类目范围）；
 * 推广货品已推导 category_id_in 时不叠导购门店 distributor；否则导购门店 id 集（推广范围 user 前 500）→ distributor_id_in 或 distributor_id>0；is_main_category 1/true/yes 主类目。只读。
 */
@Schema(name = "GoodsFrontShopCategoryLevelSuccessEnvelope")
public class GoodsFrontShopCategoryLevelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上架类目 data（2 固定键）")
	public GoodsFrontShopCategoryLevelData data;

	@Schema(name = "GoodsFrontShopCategoryLevelData", description = "小店上架顶级类目平面列表")
	public static class GoodsFrontShopCategoryLevelData {

		@Schema(description = "命中总数（不分页全量）", example = "1")
		public Long total_count;

		@Schema(description = "类目行（fromListEntity 25 平铺键，复用 GoodsFrontCategoryFlatRow；created DESC；无 → []）")
		public java.util.List<GoodsFrontCategoryFlatRowDoc> list;
	}
}
