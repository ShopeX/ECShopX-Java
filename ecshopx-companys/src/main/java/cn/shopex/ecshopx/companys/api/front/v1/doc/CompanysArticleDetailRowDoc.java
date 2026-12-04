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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；文章详情行（同列表 24 基础键但 **content 为解码正文**、release_status 不过滤；author/head_portrait 运营账号回填〔头像无 → Integer 0〕；8 个 *_lang 条件键；bring 类型 content 商品处理 + articleFocusNum/articlePraiseNum/isPraise 3 条件键 = 35 键上限）。
 */
@Schema(name = "CompanysArticleDetailRow")
public class CompanysArticleDetailRowDoc {

	@Schema(description = "文章 id", example = "1")
	public Long article_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "标题（语言切片覆盖）", example = "示例文章", nullable = true)
	public Object title;

	@Schema(description = "摘要（语言切片覆盖）", nullable = true)
	public Object summary;

	@Schema(description = "正文（decodeContentField 解码；语言切片覆盖；bring 类型经商品内容处理）")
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

	@Schema(description = "作者（语言切片覆盖；空白时回填运营账号 username 译文）", nullable = true)
	public Object author;

	@Schema(description = "操作人 id", nullable = true)
	public Object operator_id;

	@Schema(description = "发布状态（**详情不过滤 release_status，未发布也可查**）", nullable = true)
	public Object release_status;

	@Schema(description = "发布时间秒", nullable = true)
	public Object release_time;

	@Schema(description = "文章类型（缺省 general；bring 触发关注/点赞附加键）", example = "general")
	public String article_type;

	@Schema(description = "店铺 id（null → 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "头像（空白时回填运营账号头像；无 → **Integer 0**）", nullable = true)
	public Object head_portrait;

	@Schema(description = "省（语言切片覆盖）", nullable = true)
	public Object province;

	@Schema(description = "市（语言切片覆盖）", nullable = true)
	public Object city;

	@Schema(description = "区（语言切片覆盖）", nullable = true)
	public Object area;

	@Schema(description = "区域（JSON 解析〔regionsJsonForResponse〕；语言切片覆盖）", nullable = true)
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

	@Schema(description = "关注数（**条件键：article_type=bring**；{count}）", example = "{\"count\":0}")
	public java.util.Map<String, Long> articleFocusNum;

	@Schema(description = "点赞数（**条件键：bring**；{count}）", example = "{\"count\":0}")
	public java.util.Map<String, Long> articlePraiseNum;

	@Schema(description = "当前用户已赞（**条件键：bring**；匿名恒 false）", example = "false")
	public Boolean isPraise;
}
