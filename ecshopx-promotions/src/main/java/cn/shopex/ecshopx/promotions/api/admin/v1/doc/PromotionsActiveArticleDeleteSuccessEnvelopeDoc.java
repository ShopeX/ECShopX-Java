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
 * 仅 OpenAPI 文档；活动文章删除成功信封（标准 ApiResult，ActivityPromotionsController.deleteActiveArticle）。
 * data 恒 1 键 success（Boolean）：软删 UPDATE 影响 >0 行 → true；**0 行（查无/已删/跨公司）→ false，仍 HTTP 200**。
 * 副作用：UPDATE promotions_active_articles SET is_delete=true WHERE company_id+id+is_delete=false（软删，幂等失败不报错）；
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="promotions.article.delete")。
 */
@Schema(name = "PromotionsActiveArticleDeleteSuccessEnvelope")
public class PromotionsActiveArticleDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsActiveArticleDeleteDataDoc data;

	@Schema(name = "PromotionsActiveArticleDeleteData")
	public static class PromotionsActiveArticleDeleteDataDoc {

		@Schema(description = "删除结果（true 有影响行；false 0 行仍 200）", example = "true")
		public Boolean success;
	}
}
