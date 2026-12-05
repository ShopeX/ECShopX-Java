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
 * 仅 OpenAPI 文档；商品筛选条件成功信封（标准 ApiResult）。WxappGoodsItemsFilterServiceImpl.buildFilterResult：
 * filter 来源三通道：query filter=JSON 对象串（解析失败回落）→ filter[key] / filter[key][] bracket 键（重复键合并数组）→ 其余忽略；is_default 被移除。
 * 条件键格式 col 或 col|op（op：contains/like/gt/lt/gte/lte/neq/direct；col 须在 items 82 列白名单）；or 子对象为 OR 组。facet SQL 按条件聚合类目/店铺/参数/规格。只读。
 */
@Schema(name = "GoodsFrontItemsFilterSuccessEnvelope")
public class GoodsFrontItemsFilterSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "筛选聚合 data（4 固定键 + 2 条件键）")
	public GoodsFrontItemsFilterData data;

	@Schema(name = "GoodsFrontItemsFilterData", description = "筛选条件聚合")
	public static class GoodsFrontItemsFilterData {

		@Schema(description = "命中商品的主类目 id 集（去重保序；无 → []）", example = "[1]")
		public java.util.List<Long> main_category_ids;

		@Schema(description = "命中商品的店铺 id 集（>0 去重；无 → []）", example = "[9]")
		public java.util.List<Long> distributor_ids;

		@Schema(description = "商品参数聚合（attribute_type=item_params；3 键组；无 → []）")
		public java.util.List<GoodsFrontFilterAttrGroupDoc> item_params;

		@Schema(description = "商品规格聚合（attribute_type=item_spec；3 键组；无 → []）")
		public java.util.List<GoodsFrontFilterAttrGroupDoc> item_spec;

		@Schema(description = "顶级主类目行（**条件**：main_category_ids 非空才输出；5 键行）")
		public java.util.List<GoodsFrontFilterCategoryRowDoc> main_category_list;

		@Schema(description = "店铺名行（**条件**：distributor_ids 非空才输出；3 键行，前 10 条）")
		public java.util.List<GoodsFrontFilterDistributorRowDoc> distributor_list;
	}
}
