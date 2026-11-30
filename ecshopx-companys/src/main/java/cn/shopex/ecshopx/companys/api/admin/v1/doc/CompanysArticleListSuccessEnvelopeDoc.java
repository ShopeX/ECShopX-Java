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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；文章列表成功信封，对应
 * {@code ApiResult.ok(ArticleListQueryService.listDataArticle(...))}（管理端 12 参重载）：
 * data={total_count,list:[行 24 固定键 + 至多 11 条件键]}；sort 升序 → article_id 倒序；
 * 无匹配 {total_count:0,list:[]}。
 */
@Schema(name = "CompanysArticleListSuccessEnvelope")
public class CompanysArticleListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CompanysArticleListDataDoc data;

	@Schema(name = "CompanysArticleListData")
	public static class CompanysArticleListDataDoc {

		@Schema(description = "匹配总数（全量 COUNT，不受分页影响）", example = "12")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CompanysArticleListRowDoc.class),
				arraySchema = @Schema(description = "文章行（24 固定键 + 至多 11 条件键；sort 升序 → article_id 倒序；无匹配为 []）"))
		public List<CompanysArticleListRowDoc> list;
	}

	/**
	 * 行字段证据：{@code ArticleListQueryService.articleRowToMap}（24 固定键，content 恒空串）→
	 * {@code CommonLangModReadService.applyArticleListLangFromOutsideTable}（8 个 {@code *_lang}
	 * 条件键；regions 译文 JSON 解析后覆盖）→ bring 行附加 articleFocusNum/articlePraiseNum/isPraise。
	 * 列语义见 {@code Article} 实体 @MpField 注释。
	 */
	@Schema(name = "CompanysArticleListRow", description = "文章列表行（24 固定键 + 至多 11 条件键）")
	public static class CompanysArticleListRowDoc {

		@Schema(description = "文章 id", example = "5")
		public Long article_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "标题（请求语言译名非空时覆盖）", nullable = true, example = "双十一活动指南")
		public String title;

		@Schema(description = "摘要（译名非空时覆盖）", nullable = true, example = "活动时间与参与方式一览")
		public String summary;

		@Schema(description = "正文（列表恒为空串 \"\"；content_lang 有多语言译文时该条件键仍可出现）", example = "")
		public String content;

		@Schema(description = "文章排序（升序优先）", nullable = true, example = "10")
		public Integer sort;

		@Schema(description = "文章封面 URL", nullable = true, example = "https://cdn.example.com/images/article-cover.jpg")
		public String image_url;

		@Schema(description = "分享图片 URL", nullable = true, example = "https://cdn.example.com/images/article-share.jpg")
		public String share_image_url;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700086400")
		public Integer updated;

		@Schema(description = "作者（译文非空时覆盖）", nullable = true, example = "运营小编")
		public String author;

		@Schema(description = "作者（操作员）id", nullable = true, example = "3")
		public Long operator_id;

		@Schema(description = "发布状态（true 已发布 / false 未发布；库默认 true）", nullable = true, example = "true")
		public Boolean release_status;

		@Schema(description = "发布时间（Unix 秒；未发布可为 null）", nullable = true, example = "1700003600")
		public Integer release_time;

		@Schema(description = "文章类型：general 普通文章 / bring 带货文章（库默认 general）", nullable = true, example = "general")
		public String article_type;

		@Schema(description = "分销商 id（null 归 0；0=总部文章）", example = "0")
		public Long distributor_id;

		@Schema(description = "作者头像 URL", nullable = true, example = "https://cdn.example.com/images/avatar.jpg")
		public String head_portrait;

		@Schema(description = "省（译文非空时覆盖）", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "市（译文非空时覆盖）", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "区（译文非空时覆盖）", nullable = true, example = "浦东新区")
		public String area;

		@Schema(
				description = "地区名称集合（库 JSON 文本解析为数组；空/空数组归 []；解析失败保留原字符串；译文非空时以解析后 JSON 覆盖）",
				example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
		public Object regions;

		@Schema(
				description = "地区编号集合（同 regions 规则：数组 / [] / 解析失败保留原字符串；无多语言覆盖）",
				example = "[\"310000\",\"310100\",\"310115\"]")
		public Object regions_id;

		@Schema(description = "文章类目 id", nullable = true, example = "5")
		public Long category_id;

		@Schema(description = "是否 AI 生成（false 人工创建 / true AI 生成；null 归 false）", example = "false")
		public Boolean is_ai;

		@Schema(
				description = "标题多语言映射（条件键：请求语言译文有效才出现；键=规范语言标签，值=译名）",
				example = "{\"en-CN\":\"Double 11 Shopping Guide\"}")
		public Object title_lang;

		@Schema(description = "摘要多语言映射（条件键，同 title_lang）", example = "{\"en-CN\":\"Schedule and participation guide\"}")
		public Object summary_lang;

		@Schema(description = "正文多语言映射（条件键；行内 content 仍为 \"\"，译文只出现在本键）", example = "{\"en-CN\":\"Article body\"}")
		public Object content_lang;

		@Schema(description = "作者多语言映射（条件键）", example = "{\"en-CN\":\"Editor\"}")
		public Object author_lang;

		@Schema(description = "省多语言映射（条件键）", example = "{\"en-CN\":\"Shanghai\"}")
		public Object province_lang;

		@Schema(description = "市多语言映射（条件键）", example = "{\"en-CN\":\"Shanghai\"}")
		public Object city_lang;

		@Schema(description = "区多语言映射（条件键）", example = "{\"en-CN\":\"Pudong New Area\"}")
		public Object area_lang;

		@Schema(
				description = "地区名称集合多语言映射（条件键；值为译文 JSON 解析后的结构，空数组/「0」等无效值不覆盖不出现）",
				example = "{\"en-CN\":[\"Shanghai\",\"Shanghai\",\"Pudong New Area\"]}")
		public Object regions_lang;

		@Schema(
				description = "关注数（条件键：article_type=bring 才出现；Redis hash articleFocus:{company_id} 字段 article_id，缺省/非数字 0）",
				example = "{\"count\":3}")
		public Object articleFocusNum;

		@Schema(
				description = "点赞数（条件键：bring 才出现；Redis hash articlePraise:{company_id} 字段 article_id，缺省/非数字 0）",
				example = "{\"count\":5}")
		public Object articlePraiseNum;

		@Schema(description = "当前用户是否已点赞（条件键：bring 才出现；管理端列表恒 false）", example = "false")
		public Boolean isPraise;
	}
}