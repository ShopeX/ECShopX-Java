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
 * 仅 OpenAPI 文档；活动文章更新请求体（ActivityPromotionsController.updateActiveArticle，@FlexibleBody Map required=true，
 * 空 body → 422「请求体不能为空」）。**双通道 mergeInput：query 首个非空白值先取，body 同名键覆盖**；company_id 由 JWT 强制覆盖。
 * 校验（ActiveArticlesService.validateActiveArticleCoreFields，文案 MessageSource 按 Locale 本地化，缺省中文）：
 * article_title 必填非空白且 ≤200 码点；article_content/article_cover/directional_url trim 后非空白必填。
 * is_show 缺省 1（非 0 → true）；sort 缺省 0；两者非数字 → 422「排序格式不正确」。
 * id 宽松正整数解析（缺失/非数字/≤0 → 0 → 422「请选择文章」）。UPDATE 不校验存在性：0 行 → success=false 仍 200；**同时重置 is_delete=false**。
 */
@Schema(name = "PromotionsActiveArticleUpdateBody")
public class PromotionsActiveArticleUpdateBodyDoc {

	@Schema(description = "文章 ID（**必填正整数**；缺失/非数字/≤0 → 422「请选择文章」；query 同名键被 body 覆盖）", example = "1")
	public Object id;

	@Schema(description = "文章标题（**必填非空白，≤200 码点**；否则 422「文章标题必填，且最大长度不超过200个汉字」；trim 存储）", example = "双12活动攻略")
	public String article_title;

	@Schema(description = "文章内容（**必填**，trim 后非空白；否则 422「文章内容不能为空」）", example = "<p>活动详情</p>")
	public String article_content;

	@Schema(description = "封面图 URL（**必填**，trim 后非空白；否则 422「封面不能为空」）", example = "https://example.com/cover.png")
	public String article_cover;

	@Schema(description = "跳转链接（**必填**，trim 后非空白；否则 422「跳转链接不能为空」）", example = "https://example.com/act")
	public String directional_url;

	@Schema(description = "副标题（可选；null/空白 → 空串存储）", example = "")
	public String article_subtitle;

	@Schema(description = "是否展示（可选缺省 1；Number 取 intValue，字符串 parseInt；**非 0 → true**；非数字 → 422「排序格式不正确」）", example = "1")
	public Object is_show;

	@Schema(description = "排序值（可选缺省 0；Long 宽松解析；非数字 → 422「排序格式不正确」；列表按 sort DESC 排序）", example = "0")
	public Object sort;

}
