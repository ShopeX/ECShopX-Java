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

/**
 * 仅 OpenAPI 文档；获取分类可售过滤开关成功信封（**标准 ApiResult**，{@code ApiResult.ok({enabled})}，
 * ItemsCategoryController.getSaleableCategoryFilterStatus）。data 恒 1 键 enabled（boolean）。
 * 证据：{@code ItemsCategorySaleableFilterService.isEnabled}：Redis GET goods:category:saleable_filter:{companyId}，
 * 值 "1" → true，其余（含未设置）→ false；companyId≤0 → false。
 * 副作用：无（只读 Redis）。
 * @Activated(routeAlias="goods.category.saleable_filter.get")。
 */
@Schema(name = "GoodsCategorySaleableFilterGetSuccessEnvelope")
public class GoodsCategorySaleableFilterGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "开关状态（恒 1 键 enabled）")
	public GoodsCategorySaleableFilterGetDataDoc data;

	@Schema(name = "GoodsCategorySaleableFilterGetData")
	public static class GoodsCategorySaleableFilterGetDataDoc {

		@Schema(description = "分类可售过滤开关（Redis 值 \"1\" → true；未设置/其它 → false）", example = "true")
		public Boolean enabled;
	}
}