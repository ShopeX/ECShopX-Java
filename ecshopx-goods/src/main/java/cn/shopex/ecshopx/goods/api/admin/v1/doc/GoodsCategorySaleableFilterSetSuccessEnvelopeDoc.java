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
 * 仅 OpenAPI 文档；设置分类可售过滤开关成功信封（**标准 ApiResult**，{@code ApiResult.ok({enabled})}，
 * ItemsCategoryController.setSaleableCategoryFilterStatus）。data 恒 1 键 enabled（boolean，回显解析后的开关值）。
 * 证据：{@code ItemsCategorySaleableFilterService.setEnabled}：Redis SET goods:category:saleable_filter:{companyId}="1"/"0"。
 * @Activated(routeAlias="goods.category.saleable_filter.set")。
 */
@Schema(name = "GoodsCategorySaleableFilterSetSuccessEnvelope")
public class GoodsCategorySaleableFilterSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "开关结果（恒 1 键 enabled）")
	public GoodsCategorySaleableFilterSetDataDoc data;

	@Schema(name = "GoodsCategorySaleableFilterSetData")
	public static class GoodsCategorySaleableFilterSetDataDoc {

		@Schema(description = "解析后的开关值（回显；true 开启 / false 关闭）", example = "true")
		public Boolean enabled;
	}
}