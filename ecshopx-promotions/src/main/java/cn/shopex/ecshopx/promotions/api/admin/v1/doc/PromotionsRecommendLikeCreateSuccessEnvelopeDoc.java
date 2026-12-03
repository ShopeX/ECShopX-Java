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
 * 仅 OpenAPI 文档；添加猜你喜欢成功信封（标准 ApiResult，RecommendLikeCreateService.createRecommendLike）。
 * data 恒 2 键 company_id（Long）/items（**请求行原样回显**，非 DB 行）。
 * 副作用：逐行 upsert promotions_recommend_like_items（同 company+item_id 查有 → UPDATE，否则 INSERT；
 * sort=0/item_id=0/distributor_id=0 不写对应列）；**无 @Transactional、无异步任务**。POST 触发 @ShopLog。
 * @Activated(routeAlias="recommendlike.save")。
 */
@Schema(name = "PromotionsRecommendLikeCreateSuccessEnvelope")
public class PromotionsRecommendLikeCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键；items 为请求回显）")
	public PromotionsRecommendLikeCreateDataDoc data;

	@Schema(name = "PromotionsRecommendLikeCreateData")
	public static class PromotionsRecommendLikeCreateDataDoc {

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "请求商品行原样回显（含行内全部键）")
		public List<PromotionsRecommendLikeCreateBodyDoc.PromotionsRecommendLikeCreateItemDoc> items;
	}
}