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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；C 端猜你喜欢成功信封（标准 ApiResult，promotions front
 * RecommendLikeController.getRecommendLikeLists → RecommendLikeListService.getRecommendLikeLists）。
 *
 * <p>data 恒 **2 键 {total_count, list}**；行结构与管理端猜你喜欢列表**同源**
 * （复用 {@code PromotionsRecommendLikeListRow}：16 个 SQL 固定列 + NULL 补键 + 会员价/促销/跨境税/多语言增强）。
 *
 * <p>**与管理端入口的差异**（同一 service，不同入参）：
 * <ul>
 *   <li>{@code isCanSale} **恒 TRUE**（管理端按 query 决定）→ 平台分支恒过滤 {@code items.approve_status='onsale'}，
 *       店铺分支恒过滤 {@code d_items.is_can_sale=1}；</li>
 *   <li>{@code userId} 取 **claims.user_id**（管理端固定 0）→ 登录会员按真实等级算会员价，匿名仍走访客默认等级；</li>
 *   <li>{@code pageSize} 缺省 **6**（管理端缺省不同）。</li>
 * </ul>
 *
 * <p>standard 商品模型且 distributor_id≠0 → INNER JOIN 店铺商品（价格/库存/在售取店铺侧）；否则取平台 items。
 * **SQL 无 ORDER BY**（DB 自然序）；total_count=0 时**提前返回** {@code {total_count:0,list:[]}}。
 *
 * <p>副作用：无（只读 SELECT + 内存增强）。
 */
@Schema(
		name = "PromotionsFrontRecommendLikeSuccessEnvelope",
		description = "C 端猜你喜欢成功信封（data 恒 2 键；恒过滤在售；会员价按登录 user_id）")
public class PromotionsFrontRecommendLikeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsFrontRecommendLikeDataDoc data;

	@Schema(name = "PromotionsFrontRecommendLikeData")
	public static class PromotionsFrontRecommendLikeDataDoc {

		@Schema(description = "总条数（同筛选 COUNT；为 0 时 list 恒 []）", example = "6")
		public Long total_count;

		@Schema(description = "猜你喜欢行（16 SQL 键 + 增强键；**无 ORDER BY**；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "猜你喜欢行（16 SQL 键 + 增强键；无 ORDER BY）"),
				schema = @Schema(
						implementation =
								cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeListRowDoc.class))
		public List<cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsRecommendLikeListRowDoc> list;
	}
}