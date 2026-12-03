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
 * 仅 OpenAPI 文档；编辑猜你喜欢请求体（PUT /recommendlike，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 RecommendLikeCreateService.updateRecommendLike：id 宽松解析（null/空白/非数字 → null → **WHERE id IS NULL 恒查无 → 走 INSERT 新建**）；
 * 查有 → 仅覆盖非 0 的 item_id/sort（**distributor_id 不参与编辑**）。**全键可选、无 422 校验**。
 */
@Schema(name = "PromotionsRecommendLikeUpdateBody")
public class PromotionsRecommendLikeUpdateBodyDoc {

	@Schema(description = "猜你喜欢记录 ID（可选宽松解析；null/非法 → IS NULL 恒查无 → **新建行**；查有 → 更新该行）", example = "1")
	public Object id;

	@Schema(description = "SKU 商品 ID（可选宽松解析；**≠0 才覆盖 item_id 列**；0/非法忽略）", example = "101")
	public Object item_id;

	@Schema(description = "排序（可选宽松解析 Integer；**≠0 才覆盖 sort 列**；0/非法忽略）", example = "2")
	public Object sort;
}