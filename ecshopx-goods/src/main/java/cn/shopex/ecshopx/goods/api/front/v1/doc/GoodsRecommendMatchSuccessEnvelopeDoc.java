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
 * 仅 OpenAPI 文档；匹配商品推荐成功信封（标准 ApiResult）。类级 @FrontNoAuth 公开；@Activated(goods.recommend.match) 仅对 Operator JWT 会话生效（匿名 user=null 直接放行）。
 * 空结果四源：distributor 上下文无效 / main_item_ids 空 / 场景关闭 / 无候选。只读。
 */
@Schema(name = "GoodsRecommendMatchSuccessEnvelope")
public class GoodsRecommendMatchSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "匹配结果 data（恒 2 键）")
	public GoodsRecommendMatchData data;

	@Schema(name = "GoodsRecommendMatchData", description = "匹配结果")
	public static class GoodsRecommendMatchData {

		@Schema(description = "推荐商品行（10 键+会员条件键；场景关闭/无规则/上下文无效/主商品空 → []）")
		public java.util.List<GoodsRecommendMatchItemDoc> items;

		@Schema(description = "推荐条数（=items.size，场景 limit 截断后）", example = "1")
		public Integer total;
	}
}
