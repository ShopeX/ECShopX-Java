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
 * 仅 OpenAPI 文档；活动文章列表行（ActiveArticlesService.toActiveArticleRowMap:292-307，恒 12 键）。
 * 与详情差异：**is_show 为 0/1 整数、is_delete 恒 0 整数**（详情为 Boolean）。
 * title/content/cover/directional_url null → 空串；created null → 0；subtitle/updated 原样可 null。
 */
@Schema(name = "PromotionsActiveArticleListRow")
public class PromotionsActiveArticleListRowDoc {

	@Schema(description = "文章 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "标题（null → 空串）", example = "双12活动攻略")
	public String article_title;

	@Schema(description = "副标题（原样可 null）", example = "")
	public String article_subtitle;

	@Schema(description = "内容（null → 空串）", example = "<p>活动详情</p>")
	public String article_content;

	@Schema(description = "封面（null → 空串）", example = "https://example.com/cover.png")
	public String article_cover;

	@Schema(description = "跳转链接（null → 空串）", example = "https://example.com/act")
	public String directional_url;

	@Schema(description = "是否展示（**0/1 整数**）", example = "1")
	public Integer is_show;

	@Schema(description = "是否软删（**恒 0**，查询已过滤）", example = "0")
	public Integer is_delete;

	@Schema(description = "排序值", example = "0")
	public Long sort;

	@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

}
