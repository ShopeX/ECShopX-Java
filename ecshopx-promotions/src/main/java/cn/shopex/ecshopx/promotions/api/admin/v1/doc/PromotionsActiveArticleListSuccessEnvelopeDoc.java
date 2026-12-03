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
 * 仅 OpenAPI 文档；活动文章列表成功信封（标准 ApiResult，ActivityPromotionsController.getActiveArticleList）。
 * data 恒 2 键 total_count（Long）/list（行恒 12 键）。
 * 过滤 company_id+is_delete=false + article_title/article_subtitle LIKE + article_content **精确** + updated ≥/≤（独立生效）；
 * sort DESC, id DESC，DB 分页（page 缺省 1、**page_size 缺省 10**）。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.article.list")。
 */
@Schema(name = "PromotionsActiveArticleListSuccessEnvelope")
public class PromotionsActiveArticleListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsActiveArticleListDataDoc data;

	@Schema(name = "PromotionsActiveArticleListData")
	public static class PromotionsActiveArticleListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "文章行数组（恒 12 键；无数据 []）")
		public List<PromotionsActiveArticleListRowDoc> list;
	}
}
