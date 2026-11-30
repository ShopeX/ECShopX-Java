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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新文章成功信封，对应
 * {@code ApiResult.ok(ArticleUpdateService.toColumnNamesData(entity))}：data 24 键
 * （更新后内存实体直映射；content/regions/regions_id JSON 解码；非默认语言时被剥离字段为主表旧值）。
 */
@Schema(name = "CompanysArticleUpdateSuccessEnvelope")
public class CompanysArticleUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后文章（24 键；非默认语言更新时 title/summary/content/author/province/city/area/regions 为主表旧值）")
	public CompanysArticleUpdateDataDoc data;

	@Schema(name = "CompanysArticleUpdateData")
	public static class CompanysArticleUpdateDataDoc {

		@Schema(description = "文章 id", example = "5")
		public Long article_id;

		@Schema(description = "公司 id（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "标题（非默认语言更新时为主表旧值）", nullable = true, example = "双十一活动指南（修订版）")
		public String title;

		@Schema(description = "摘要（非默认语言更新时为主表旧值）", nullable = true, example = "活动时间与参与方式一览")
		public String summary;

		@Schema(
				description = "正文（库 JSON 串解码还原；非默认语言更新时为主表旧值）",
				nullable = true,
				example = "<p>活动时间与参与方式一览（修订版）</p>")
		public Object content;

		@Schema(description = "文章排序", nullable = true, example = "10")
		public Integer sort;

		@Schema(description = "文章封面 URL", nullable = true, example = "https://cdn.example.com/images/article-cover.jpg")
		public String image_url;

		@Schema(description = "分享图片 URL", nullable = true, example = "https://cdn.example.com/images/article-share.jpg")
		public String share_image_url;

		@Schema(description = "创建时间（Unix 秒；本接口不可改）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；有列变更时服务端刷新）", nullable = true, example = "1700086400")
		public Integer updated;

		@Schema(description = "作者（非默认语言更新时为主表旧值）", nullable = true, example = "运营小编")
		public String author;

		@Schema(description = "作者（操作员）id（JWT 注入）", example = "3")
		public Long operator_id;

		@Schema(description = "发布状态", nullable = true, example = "true")
		public Boolean release_status;

		@Schema(description = "发布时间（Unix 秒：传 release_status 真值分支刷新为当前秒、假值分支置 0）", nullable = true, example = "1700086400")
		public Integer release_time;

		@Schema(description = "文章类型", nullable = true, example = "general")
		public String article_type;

		@Schema(description = "分销商 id（null 归 0；本接口不可改）", example = "0")
		public Long distributor_id;

		@Schema(description = "作者头像 URL", nullable = true, example = "https://cdn.example.com/images/avatar.jpg")
		public String head_portrait;

		@Schema(description = "省（regions 回填可改；非默认语言更新时为主表旧值）", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "市（非默认语言更新时为主表旧值）", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "区（regions 恰 2 项时置空串；非默认语言更新时为主表旧值）", nullable = true, example = "浦东新区")
		public String area;

		@Schema(
				description = "地区名称集合（JSON 解码；null/空串归 []；非默认语言更新时为主表旧值）",
				example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
		public Object regions;

		@Schema(description = "地区编号集合（JSON 解码；null/空串归 []）", example = "[\"310000\",\"310100\",\"310115\"]")
		public Object regions_id;

		@Schema(description = "文章栏目 id", nullable = true, example = "5")
		public Long category_id;

		@Schema(description = "是否 AI 生成（null 归 false；本接口不可改）", example = "false")
		public Boolean is_ai;
	}
}