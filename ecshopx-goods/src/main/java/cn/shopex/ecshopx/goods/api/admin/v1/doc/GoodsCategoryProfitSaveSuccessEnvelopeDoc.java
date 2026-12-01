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
 * 仅 OpenAPI 文档；类目分润保存成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ItemsCategoryProfitController.saveItemsCategoryProfit）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ItemsCategoryProfitSaveService.save}（@Transactional）：DELETE 旧配置 + INSERT items_category_profit
 * （profit_type="1"）+ UPDATE 该类目商品 popularize 分润比例；insert≠1 → 200+422「保存商品分类导购分润配置失败」。
 * @Activated(routeAlias="goods.category.profit.save")。
 */
@Schema(name = "GoodsCategoryProfitSaveSuccessEnvelope")
public class GoodsCategoryProfitSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public GoodsCategoryProfitSaveDataDoc data;

	@Schema(name = "GoodsCategoryProfitSaveData")
	public static class GoodsCategoryProfitSaveDataDoc {

		@Schema(description = "操作是否成功（保存完成固定 true）", example = "true")
		public Boolean status;
	}
}