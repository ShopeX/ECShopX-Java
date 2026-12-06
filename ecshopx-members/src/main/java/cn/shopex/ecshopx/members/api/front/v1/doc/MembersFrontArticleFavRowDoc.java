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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 心愿单列表文章行（front MembersController.getArticleFavList）。
 * 证据：{@code ArticleListQueryService.articleRowToMap}（基础 24 键，content 恒空串）+
 * {@code CommonLangModReadService.enrichArticleRowsWithListLang}（8 个 *_lang 条件键：
 * title_lang/summary_lang/content_lang/author_lang/province_lang/city_lang/area_lang/regions_lang，
 * **键名运行时决定**=请求语言标签（langue.list：zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU），单请求语言 → 每 map 恒至多 1 键，
 * 值=该语种译文，同时覆盖对应主键值；真实样例见各字段 example 与信封 success-lang example）+
 * {@code MemberArticleFavListService} 逐行覆写 isPraise（恒在）= 25 固定键 + 8 条件键。
 * **无 bring 关注/点赞数附加键**（articleFocusNum/articlePraiseNum 不在本端点）。
 * 排序 article.created 倒序（非收藏时间序）；文章查询单页最多 100 行（服务内固定 Page(1,100)）。
 */
@Schema(name = "MembersFrontArticleFavRow", description = "心愿单文章行（25 固定键 + 8 个 *_lang 条件键；动态语言键见类注释）")
public class MembersFrontArticleFavRowDoc {

	@Schema(description = "文章 id", example = "1")
	public Long article_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "标题（语言切片覆盖）", example = "示例文章", nullable = true)
	public Object title;

	@Schema(description = "摘要（语言切片覆盖）", nullable = true)
	public Object summary;

	@Schema(description = "**恒空串**（列表不返回正文；语言切片可覆盖）", example = "")
	public String content;

	@Schema(description = "排序值", nullable = true)
	public Object sort;

	@Schema(description = "封面图", nullable = true)
	public Object image_url;

	@Schema(description = "分享图", nullable = true)
	public Object share_image_url;

	@Schema(description = "创建时间秒", nullable = true)
	public Object created;

	@Schema(description = "更新时间秒", nullable = true)
	public Object updated;

	@Schema(description = "作者（语言切片覆盖）", nullable = true)
	public Object author;

	@Schema(description = "操作人 id", nullable = true)
	public Object operator_id;

	@Schema(description = "发布状态（DB 原值，本查询不过滤发布状态）", example = "true", nullable = true)
	public Object release_status;

	@Schema(description = "发布时间秒", nullable = true)
	public Object release_time;

	@Schema(description = "文章类型（缺省 general；本端点无 bring 关注/点赞数附加键）", example = "general")
	public String article_type;

	@Schema(description = "店铺 id（null → 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "头像", nullable = true)
	public Object head_portrait;

	@Schema(description = "省（语言切片覆盖）", nullable = true)
	public Object province;

	@Schema(description = "市（语言切片覆盖）", nullable = true)
	public Object city;

	@Schema(description = "区（语言切片覆盖）", nullable = true)
	public Object area;

	@Schema(description = "区域（JSON 解析；空白 → []；解析失败原串；语言切片覆盖）", nullable = true)
	public Object regions;

	@Schema(description = "区域 id（同上）", nullable = true)
	public Object regions_id;

	@Schema(description = "栏目 id", nullable = true)
	public Object category_id;

	@Schema(description = "AI 标记（null → false）", example = "false", nullable = true)
	public Object is_ai;

	@Schema(description = "title 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> title_lang;

	@Schema(description = "summary 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> summary_lang;

	@Schema(description = "content 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> content_lang;

	@Schema(description = "author 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> author_lang;

	@Schema(description = "province 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> province_lang;

	@Schema(description = "city 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> city_lang;

	@Schema(description = "area 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> area_lang;

	@Schema(description = "regions 语言切片（**条件键：请求语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"译文\"}")
	public java.util.Map<String, Object> regions_lang;

	@Schema(description = "当前用户已赞（**本端点恒在**：Redis HGET articlePraiseUser:{cid}:{aid} field=user_id 非空 → true；逐行覆写，与 article_type 无关）", example = "false")
	public Boolean isPraise;
}
