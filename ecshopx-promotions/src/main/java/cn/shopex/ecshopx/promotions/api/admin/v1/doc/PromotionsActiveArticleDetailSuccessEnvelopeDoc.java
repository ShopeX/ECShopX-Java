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
 * 仅 OpenAPI 文档；活动文章详情成功信封（标准 ApiResult，ActivityPromotionsController.getActiveArticleDetail）。
 * data 双形态：查有（company_id+id+is_delete=false）→ 对象恒 12 键（PromotionsActiveArticleDetailRow）；
 * **id 前导解析为 0 或查无/已删 → 空数组 []**（不报错）。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.article.detail")。
 */
@Schema(name = "PromotionsActiveArticleDetailSuccessEnvelope")
public class PromotionsActiveArticleDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "查有为对象（恒 12 键）；**id 非法/查无/已删为空数组 []**",
			oneOf = {PromotionsActiveArticleDetailRowDoc.class})
	public Object data;
}
