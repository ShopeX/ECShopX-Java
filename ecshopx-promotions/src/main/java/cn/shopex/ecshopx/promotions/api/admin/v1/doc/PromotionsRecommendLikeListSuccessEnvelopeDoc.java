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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；猜你喜欢列表成功信封（标准 ApiResult，RecommendLikeController.getRecommendLikeLists）。
 * data 恒 2 键 total_count/list（行见 PromotionsRecommendLikeListRow）。
 * standard 模型且 distributor_id≠0 → INNER JOIN 店铺商品（价格/库存/在售取店铺侧）；否则平台 items。
 * **无 ORDER BY**（DB 自然序）；pageSize≤0 → 不加 LIMIT（全量偏移后返回）。userId 固定 0（访客默认会员等级）。
 * 副作用：无（只读 + 会员价/促销/跨境税/多语言增强）；GET 不触发 @ShopLog。@Activated(routeAlias="recommendlike.list")。
 */
@Schema(name = "PromotionsRecommendLikeListSuccessEnvelope")
public class PromotionsRecommendLikeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsRecommendLikeListDataDoc data;

	@Schema(name = "PromotionsRecommendLikeListData")
	public static class PromotionsRecommendLikeListDataDoc {

		@Schema(description = "总条数（Long，同筛选 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "猜你喜欢行数组（16 SQL 键 + 增强键；无数据 []）")
		public List<PromotionsRecommendLikeListRowDoc> list;
	}
}