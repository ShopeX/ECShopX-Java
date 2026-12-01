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
 * 仅 OpenAPI 文档；删除商品推荐规则成功信封（标准 ApiResult，GoodsRecommendRuleAdminController.deleteRule）。
 * 证据：控制器返回 ApiResult.ok(Map.of("id", id))——data 固定 {id:路径规则 ID}。
 * 副作用（事务）：DELETE goods_recommend_rule + 主商品关联（goods_recommend_rule_main_item）
 * + 推荐商品关联（goods_recommend_rule_recommend_item），均按 company_id+rule_id；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsRecommendRuleDeleteSuccessEnvelope")
public class GoodsRecommendRuleDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public GoodsRecommendRuleDeleteDataDoc data;

	@Schema(name = "GoodsRecommendRuleDeleteData")
	public static class GoodsRecommendRuleDeleteDataDoc {

		@Schema(description = "已删除的规则 ID（路径 id 原值）", example = "1")
		public Long id;
	}
}