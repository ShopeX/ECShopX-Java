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
 * 仅 OpenAPI 文档；文章详情成功信封，对应
 * {@code ApiResult.ok(ArticleDetailQueryService.infoDataArticle(...))}（管理端 userId=0 重载）：
 * data=详情行 24 固定键 + 至多 11 条件键；**id 非法/查无时 data 为空数组 []（HTTP 200 成功信封）**。
 */
@Schema(name = "CompanysArticleDetailSuccessEnvelope")
public class CompanysArticleDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "文章详情（24 固定键 + 至多 11 条件键；id 非法/查无时整个 data 为 []）")
	public CompanysArticleDetailRowDoc data;

	/**
	 * 行字段证据：{@code ArticleDetailQueryService.toDetailRowMap}（24 固定键，content JSON 解码）→
	 * {@code CommonLangModReadService.enrichArticleRowsWithListLang}（8 个 {@code *_lang} 条件键）→
	 * operator 补全（author 空时回填用户名、head_portrait 空时回填账号头像或数字 0）→
	 * bring 行 {@code processBringArticleContent}（goods/film 块富化）+ articleFocusNum/articlePraiseNum/isPraise。
	 */
	@Schema(name = "CompanysArticleDetailRow", description = "文章详情行（24 固定键 + 至多 11 条件键）")
	public static class CompanysArticleDetailRowDoc {

		@Schema(description = "文章 id", example = "5")
		public Long article_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "标题（请求语言译名非空时覆盖）", nullable = true, example = "双十一活动指南")
		public String title;

		@Schema(description = "摘要（译名非空时覆盖）", nullable = true, example = "活动时间与参与方式一览")
		public String summary;

		@Schema(
				description = "正文（库 JSON 串解码：字符串还原为字符串、数组还原为块结构；解析失败保留原串；"
						+ "bring 且为数组时经块处理：base.padded 与 config 布尔键归一、height/interval 转 int（非法归 0）、"
						+ "goods 块富化商品、film 块补素材 url）",
				nullable = true,
				example = "<p>活动时间与参与方式一览</p>")
		public Object content;

		@Schema(description = "文章排序", nullable = true, example = "10")
		public Integer sort;

		@Schema(description = "文章封面 URL", nullable = true, example = "https://cdn.example.com/images/article-cover.jpg")
		public String image_url;

		@Schema(description = "分享图片 URL", nullable = true, example = "https://cdn.example.com/images/article-share.jpg")
		public String share_image_url;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700086400")
		public Integer updated;

		@Schema(
				description = "作者（译名非空时覆盖；仍为空且 operator_id>0 查到账号时回填账号 username（含账号多语言译名））",
				nullable = true,
				example = "运营小编")
		public String author;

		@Schema(description = "作者（操作员）id", nullable = true, example = "3")
		public Long operator_id;

		@Schema(description = "发布状态（true 已发布 / false 未发布）", nullable = true, example = "true")
		public Boolean release_status;

		@Schema(description = "发布时间（Unix 秒；未发布可为 null）", nullable = true, example = "1700003600")
		public Integer release_time;

		@Schema(description = "文章类型：general 普通文章 / bring 带货文章", nullable = true, example = "general")
		public String article_type;

		@Schema(description = "分销商 id（null 归 0；0=总部文章）", example = "0")
		public Long distributor_id;

		@Schema(
				description = "作者头像（空且 operator_id>0 查到账号时回填账号头像；账号头像也为空时回填**数字 0**（非字符串））",
				nullable = true,
				example = "https://cdn.example.com/images/avatar.jpg")
		public Object head_portrait;

		@Schema(description = "省（译文非空时覆盖）", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "市（译文非空时覆盖）", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "区（译文非空时覆盖）", nullable = true, example = "浦东新区")
		public String area;

		@Schema(
				description = "地区名称集合（JSON 解码；null/空串归 []；解析失败保留原串；译文非空时以解析后 JSON 覆盖）",
				example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
		public Object regions;

		@Schema(description = "地区编号集合（同 regions 规则；无多语言覆盖）", example = "[\"310000\",\"310100\",\"310115\"]")
		public Object regions_id;

		@Schema(description = "文章类目 id", nullable = true, example = "5")
		public Long category_id;

		@Schema(description = "是否 AI 生成（null 归 false）", example = "false")
		public Boolean is_ai;

		@Schema(
				description = "标题多语言映射（条件键：请求语言译文有效才出现；键=规范语言标签，值=译名）",
				example = "{\"en-CN\":\"Double 11 Shopping Guide\"}")
		public Object title_lang;

		@Schema(description = "摘要多语言映射（条件键）", example = "{\"en-CN\":\"Schedule and participation guide\"}")
		public Object summary_lang;

		@Schema(description = "正文多语言映射（条件键；值为译文 JSON 解析后的结构）", example = "{\"en-CN\":\"Article body\"}")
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
				description = "地区名称集合多语言映射（条件键；值为译文 JSON 解析后的结构）",
				example = "{\"en-CN\":[\"Shanghai\",\"Shanghai\",\"Pudong New Area\"]}")
		public Object regions_lang;

		@Schema(
				description = "关注数（条件键：article_type=bring 才出现；Redis hash articleFocus:{company_id} 字段 article_id，缺省/非数字 0）",
				example = "{\"count\":3}")
		public Object articleFocusNum;

		@Schema(
				description = "点赞数（条件键：bring 才出现；Redis hash articlePraise:{company_id}，缺省/非数字 0）",
				example = "{\"count\":5}")
		public Object articlePraiseNum;

		@Schema(description = "当前用户是否已点赞（条件键：bring 才出现；管理端 userId=0 恒 false）", example = "false")
		public Boolean isPraise;
	}

	/**
	 * bring 正文块（content 数组元素）中服务端读取/归一/写入的键；块内其余键为编辑器数据原样透传
	 * （键名运行时决定，无固定 schema）。证据：{@code ArticleDetailQueryService.processBringArticleContent}。
	 */
	@Schema(name = "CompanysArticleContentBlock", description = "bring 正文块（服务端处理键；其余键编辑器数据透传）")
	public static class CompanysArticleContentBlockDoc {

		@Schema(description = "块类型（服务端识别 goods/film；其余类型仅做 config 归一后透传）", example = "goods")
		public String name;

		@Schema(
				description = "基础配置（透传；含 padded 键时归一为布尔：null/数值 0/空白/\"false\"/\"0\"→false，其余→true）",
				example = "{\"padded\":true}")
		public Object base;

		@Schema(
				description = "块配置（透传；content/dot/dotCover/padded/rounded/bold/italic 出现时归一为布尔；"
						+ "height/interval 出现时转 int，非法归 0）",
				example = "{\"padded\":false,\"height\":200}")
		public Object config;

		@ArraySchema(
				schema = @Schema(implementation = CompanysArticleGoodsRowDoc.class),
				arraySchema = @Schema(description = "goods 块商品行（name=goods 时；item_id 有效且商品查到时富化 6 键）"))
		public List<CompanysArticleGoodsRowDoc> data;
	}

	/** goods 块商品行：item_id 为读取键，其余 6 键为 items 表批量查询命中后写入。 */
	@Schema(name = "CompanysArticleGoodsRow", description = "bring 正文 goods 块商品行（读取 item_id + 富化 6 键）")
	public static class CompanysArticleGoodsRowDoc {

		@Schema(description = "商品 id（读取键：Number/数字字符串 >0 才参与富化；非法跳过）", example = "101")
		public Object item_id;

		@Schema(description = "商品名（items.item_name）", nullable = true, example = "无线蓝牙耳机")
		public String item_name;

		@Schema(description = "商品主图（items.pics JSON 数组首元素；无图空串）", example = "https://cdn.example.com/images/item-101.jpg")
		public String img_url;

		@Schema(description = "价格（items.price 数值原样）", nullable = true, example = "199.00")
		public Object price;

		@Schema(description = "销量（items.sales 数值原样）", nullable = true, example = "1200")
		public Object sales;

		@Schema(description = "当前会员是否收藏（管理端 userId=0 恒 false）", example = "false")
		public Boolean favStatus;

		@Schema(description = "商品是否在售（items.approve_status trim == onsale）", example = "true")
		public Boolean itemStatus;
	}

	/** film 块素材行：media_id 为读取键，url 为解析成功才写入的条件键。 */
	@Schema(name = "CompanysArticleFilmRow", description = "bring 正文 film 块素材行（读取 media_id + 条件 url）")
	public static class CompanysArticleFilmRowDoc {

		@Schema(
				description = "素材 id 或 URL（读取键：http(s)/ftp/www 开头直接作为 url；否则用 JWT authorizer_appid "
						+ "调微信公众号永久素材接口取 down_url/url，失败/无 appid 不写 url）",
				example = "MEDIA_ID_123")
		public Object media_id;

		@Schema(description = "素材播放地址（条件键：解析成功才写入/覆盖）", example = "https://mp.weixin.qq.com/material/video.mp4")
		public String url;
	}
}