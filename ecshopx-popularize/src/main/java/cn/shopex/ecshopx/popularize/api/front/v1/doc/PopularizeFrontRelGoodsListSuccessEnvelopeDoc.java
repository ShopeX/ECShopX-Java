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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；关联商品列表成功信封（标准 ApiResult，popularize front PromoterController.getPromoterGoods →
 * PromoterFrontGetPromoterGoodsService.getPromoterGoods）。
 *
 * <p>证据：控制器 {@code body.put("goods_id", ids)} —— data 恒 **1 键 goods_id**，值为 **商品 ID 数组（Long）**，
 * **无 total_count、无商品详情**（只返回 ID 列表）。
 *
 * <p>查询：{@code countBasePromoterGoods}（popularize_promoter_goods，company_id+user_id，goods_id 非 null 时等值）
 * ≤0 → 直接返回 []；否则 {@code listPagedGoodsIdsJoinedRebate} LEFT JOIN items，
 * **非「全部商品」模式时追加 items.rebate=1 过滤**，ORDER BY pg.id ASC，LIMIT/OFFSET 分页，
 * 结果经 LinkedHashSet **去重且保序**（去重发生在分页之后，故单页实际条数可能少于 pageSize）。
 *
 * <p>「全部商品」模式取自公司配置 goods：null/false/数字 0/空串/\"0\" → false；\"all\"（忽略大小写）/其他非空串/
 * 非空集合/非空 Map/true/非 0 数字 → true。
 *
 * <p>副作用：无（只读 SELECT + Redis 配置读取）。
 */
@Schema(name = "PopularizeFrontRelGoodsListSuccessEnvelope")
public class PopularizeFrontRelGoodsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "关联商品 ID 列表（恒 1 键）")
	public PopularizeFrontRelGoodsListDataDoc data;

	@Schema(name = "PopularizeFrontRelGoodsListData")
	public static class PopularizeFrontRelGoodsListDataDoc {

		@ArraySchema(
				arraySchema =
						@Schema(
								description =
										"商品 ID 数组（pg.id ASC，分页后去重保序；无关联/基线计数为 0 → []）"),
				schema = @Schema(type = "integer", implementation = Long.class, description = "商品 ID", example = "1001"))
		public List<Long> goods_id;
	}
}