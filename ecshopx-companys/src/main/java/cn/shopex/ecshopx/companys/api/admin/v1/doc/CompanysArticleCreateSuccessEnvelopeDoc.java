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
 * 仅 OpenAPI 文档；创建文章成功信封，对应
 * {@code ApiResult.ok(ArticleCreateService.toColumnNamesData(entity))}：data 24 键
 * （插入后内存实体直映射；content/regions/regions_id JSON 解码；非默认语言时被剥离字段为 null）。
 */
@Schema(name = "CompanysArticleCreateSuccessEnvelope")
public class CompanysArticleCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建文章（24 键；非默认语言创建时 title/summary/content/author/province/city/area 为 null，regions 为 []）")
	public CompanysArticleCreateDataDoc data;

	@Schema(name = "CompanysArticleCreateData")
	public static class CompanysArticleCreateDataDoc {

		@Schema(description = "文章 id（自增）", example = "5")
		public Long article_id;

		@Schema(description = "公司 id（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "标题（非默认语言创建时主表未写 → null）", nullable = true, example = "双十一活动指南")
		public String title;

		@Schema(description = "摘要（未传或非默认语言时 null）", nullable = true, example = "活动时间与参与方式一览")
		public String summary;

		@Schema(
				description = "正文（入库 JSON 串解码还原：字符串输入还原为字符串，对象/数组还原为结构；解析失败保留原串；非默认语言时 null）",
				nullable = true,
				example = "<p>活动时间与参与方式一览</p>")
		public Object content;

		@Schema(description = "排序（未传/无效值时 null）", nullable = true, example = "10")
		public Integer sort;

		@Schema(description = "文章封面 URL", nullable = true, example = "https://cdn.example.com/images/article-cover.jpg")
		public String image_url;

		@Schema(description = "分享图片 URL", nullable = true, example = "https://cdn.example.com/images/article-share.jpg")
		public String share_image_url;

		@Schema(description = "创建时间（Unix 秒，服务端生成）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，服务端生成）", nullable = true, example = "1700000000")
		public Integer updated;

		@Schema(description = "作者（非默认语言时 null）", nullable = true, example = "运营小编")
		public String author;

		@Schema(description = "作者（操作员）id（JWT 注入）", example = "3")
		public Long operator_id;

		@Schema(description = "发布状态（缺省 true；传 null/false/0/空白/\"false\" 为 false）", nullable = true, example = "true")
		public Boolean release_status;

		@Schema(description = "发布时间（Unix 秒：发布=true 传键时为当前秒、false 传键时 0；缺省 null）", nullable = true, example = "1700000000")
		public Integer release_time;

		@Schema(description = "文章类型（缺省 general）", nullable = true, example = "general")
		public String article_type;

		@Schema(description = "分销商 id（缺省 0=总部文章）", example = "0")
		public Long distributor_id;

		@Schema(description = "作者头像 URL", nullable = true, example = "https://cdn.example.com/images/avatar.jpg")
		public String head_portrait;

		@Schema(description = "省（bring 双传 regions_id+regions 时由 regions[0] 回填；非默认语言时 null）", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "市（regions[1] 回填；非默认语言时 null）", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "区（regions[2] 回填；非默认语言时 null）", nullable = true, example = "浦东新区")
		public String area;

		@Schema(
				description = "地区名称集合（JSON 解码；null/空串归 []；非默认语言时 []）",
				example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
		public Object regions;

		@Schema(description = "地区编号集合（JSON 解码；null/空串归 []）", example = "[\"310000\",\"310100\",\"310115\"]")
		public Object regions_id;

		@Schema(description = "文章栏目 id（必填传入）", example = "5")
		public Long category_id;

		@Schema(description = "是否 AI 生成（本接口不可传，恒 false）", example = "false")
		public Boolean is_ai;
	}
}