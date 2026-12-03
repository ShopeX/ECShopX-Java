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

/**
 * 仅 OpenAPI 文档；编辑猜你喜欢成功信封（标准 ApiResult，RecommendLikeCreateService.updateRecommendLike → toRecommendLikeRowMap）。
 * data 恒 5 键 id/company_id/distributor_id/item_id/sort（DB 实体值；未设置列 null）。
 * 副作用：查有 UPDATE / 查无（含 id IS NULL）INSERT promotions_recommend_like_items；无 @Transactional、无异步任务。PUT 触发 @ShopLog。
 * @Activated(routeAlias="recommendlike.update")。
 */
@Schema(name = "PromotionsRecommendLikeUpdateSuccessEnvelope")
public class PromotionsRecommendLikeUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "编辑后行（恒 5 键）")
	public PromotionsRecommendLikeUpdateDataDoc data;

	@Schema(name = "PromotionsRecommendLikeUpdateData")
	public static class PromotionsRecommendLikeUpdateDataDoc {

		@Schema(description = "记录 ID（新建时为生成 ID）", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "店铺 ID（编辑不改动；未设置 null）", example = "0")
		public Long distributor_id;

		@Schema(description = "SKU 商品 ID（未设置 null）", example = "101")
		public Long item_id;

		@Schema(description = "排序（未设置 null）", example = "2")
		public Integer sort;
	}
}