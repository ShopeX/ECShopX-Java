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
 * 仅 OpenAPI 文档；删除猜你喜欢成功信封（标准 ApiResult，RecommendLikeDeleteService.delRecommendLike）。
 * data 恒 1 键 status **双形态**：path id="all" → **Integer 删除行数**（按 company 全删）；
 * 其他（数字 → deleteById；空白/非数字 → 无操作）→ **Boolean true**。
 * **单 ID 删除 deleteById(pk) 不带 company 条件**（跨公司可删，如实标注）；无 422、无 @Transactional、无异步。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="recommendlike.delete")。
 */
@Schema(name = "PromotionsRecommendLikeDeleteSuccessEnvelope")
public class PromotionsRecommendLikeDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsRecommendLikeDeleteDataDoc data;

	@Schema(name = "PromotionsRecommendLikeDeleteData")
	public static class PromotionsRecommendLikeDeleteDataDoc {

		@Schema(description = "id=all → Integer 删除行数（按 company 全删，可为 0）；单 ID/非法 ID → Boolean true（非法 ID 无操作仍 true）",
				example = "true")
		public Object status;
	}
}