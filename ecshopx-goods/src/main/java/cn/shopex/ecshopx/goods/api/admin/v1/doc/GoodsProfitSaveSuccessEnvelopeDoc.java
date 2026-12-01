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
 * 仅 OpenAPI 文档；导购分润保存成功信封（标准 ApiResult，ItemsProfitController.saveGoodsProfit）。
 * data 固定 {status:true}。
 * 副作用（事务）：先删 items_profit（company_id + 条目 item_id 集）；type≠0 插入 items_profit（profit_type/profit_conf JSON）
 * + 更新 items.profit_type（1→2 比例 / 2→3 金额）+ profit_fee（type=1 popularize/100×price DOWN；type=2 popularize DOWN）；
 * type=0 类目分润配置命中 → items.profit_type=1+比例，否则分销配置推广百分比 → profit_type=0+比例；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsProfitSaveSuccessEnvelope")
public class GoodsProfitSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public GoodsProfitSaveDataDoc data;

	@Schema(name = "GoodsProfitSaveData")
	public static class GoodsProfitSaveDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}