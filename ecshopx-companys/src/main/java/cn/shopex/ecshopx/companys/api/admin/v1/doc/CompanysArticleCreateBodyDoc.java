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
 * 仅 OpenAPI 文档；创建文章请求体（{@code @FlexibleBody Map}，required=true）。
 * 证据：{@code ArticleController.createDataArticle}（company_id/operator_id 取自 Operator JWT）→
 * {@code ArticleCreateService.create}（13 键白名单 + body 直读 distributor_id/country_code；
 * content/category_id/title 必填校验；非默认语言剥离 8 个多语言字段只写多语言表）。
 */
@Schema(
		name = "CompanysArticleCreateBody",
		description =
				"创建文章请求体（13 白名单键 + distributor_id + country_code；JSON / form / multipart 均可；"
						+ "company_id/operator_id 由 JWT 注入不可传；created/updated/article_id/is_ai 不在白名单，服务端生成）")
public class CompanysArticleCreateBodyDoc {

	@Schema(
			description = "标题（必填：null/空白/\"0\"/数值 0 报「文章标题必填」HTTP 200+422；非默认语言时不写主表、只写多语言表，响应 title 为 null）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "双十一活动指南")
	public String title;

	@Schema(
			description = "正文（必填：null/false/0/空白/\"0\"/空集合 报「文章内容不能为空」HTTP 200+422；"
					+ "入库前 JSON 序列化（字符串会带引号存储），响应解码还原；非默认语言只写多语言表）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "<p>活动时间与参与方式一览</p>")
	public Object content;

	@Schema(
			description = "文章栏目 id（必填：null/空白/0/\"0\" 报「文章栏目必填」HTTP 200+422；"
					+ "非数字字符串 NumberFormatException 未捕获 → HTTP 500；不校验栏目存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "5")
	public Object category_id;

	@Schema(description = "作者（可选；null 存 null，其余 String.valueOf；非默认语言只写多语言表）", nullable = true, example = "运营小编")
	public String author;

	@Schema(description = "摘要（可选；null 存 null；非默认语言只写多语言表）", nullable = true, example = "活动时间与参与方式一览")
	public String summary;

	@Schema(description = "排序（可选；Number/数字字符串，非数字 → HTTP 500；\"0\"/0 视为无值不写，库值 null）", example = "10")
	public Object sort;

	@Schema(description = "分享图片 URL（可选；有效值才写）", example = "https://cdn.example.com/images/article-share.jpg")
	public String share_image_url;

	@Schema(description = "文章封面 URL（可选；有效值才写）", example = "https://cdn.example.com/images/article-cover.jpg")
	public String image_url;

	@Schema(
			description = "文章类型（可选；缺省 general；bring 带货文章（忽略大小写判定）：regions_id 与 regions 同传时"
					+ "按 regions 前 3 项回填 province/city/area）",
			example = "general")
	public String article_type;

	@Schema(
			description = "发布状态（可选；键出现才处理：null/false/数值 0/空白/\"false\"（忽略大小写）→ false 且 release_time=0；"
					+ "**其余（含字符串 \"0\"）→ true 且 release_time=当前 Unix 秒**；缺省实体默认 true、release_time null）",
			example = "true")
	public Object release_status;

	@Schema(description = "作者头像 URL（可选；null 存 null）", nullable = true, example = "https://cdn.example.com/images/avatar.jpg")
	public String head_portrait;

	@Schema(
			description = "地区编号集合（可选；数组/值 JSON 序列化入库；有效值才写；bring 且与 regions 同传时触发地区回填）",
			example = "[\"310000\",\"310100\",\"310115\"]")
	public Object regions_id;

	@Schema(
			description = "地区名称集合（可选；数组 JSON 入库；bring 且与 regions_id 同传时前 3 项依次回填 province/city/area；"
					+ "非默认语言只写多语言表）",
			example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
	public Object regions;

	@Schema(
			description = "分销商 id（非白名单但 body 直读：键出现则 Number/数字字符串解析，null/空白归 0；"
					+ "非数字 → HTTP 500；缺省 0=总部文章）",
			example = "0")
	public Object distributor_id;

	@Schema(
			description = "语言标签（非白名单但参与语言解析：body country_code 优先，缺省 query country_code/Accept-Language/默认语言；"
					+ "非默认语言时 title/summary/content/author/province/city/area/regions 不写主表、写 companys_article 多语言表）",
			example = "zh-CN")
	public String country_code;
}