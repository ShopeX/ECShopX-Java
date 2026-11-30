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
 * 仅 OpenAPI 文档；更新文章请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ArticleController.updateDataArticle}（**全部 query 参数并入 merged，body 同名键覆盖**）→
 * {@code ArticleUpdateService.updateDataArticle}（13 键白名单；content 必填；逐键有效值 + 差异比较才更新；
 * regions_id+regions 同传回填 province/city/area；非默认语言剥离 8 个多语言字段只写多语言表）。
 */
@Schema(
		name = "CompanysArticleUpdateBody",
		description =
				"更新文章请求体（13 白名单键 + country_code；content 必填，其余键出现且有效值才更新；"
						+ "文本键仅非空字符串且非 \"0\" 生效（数值被忽略）；数值键非数字字符串静默忽略；"
						+ "distributor_id/created/updated/is_ai 不可更新；company_id/operator_id 由 JWT 注入）")
public class CompanysArticleUpdateBodyDoc {

	@Schema(
			description = "正文（**必填**：缺失或 null/false/0/空白/\"0\"/空集合 报「文章内容不能为空」HTTP 200+422；"
					+ "JSON 序列化后与库值不同才更新；非默认语言剥离主表、译值写多语言表，响应 content 为主表旧值）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "<p>活动时间与参与方式一览（修订版）</p>")
	public Object content;

	@Schema(description = "标题（非空字符串且非 \"0\" 且与库值 trim 后不同才更新；非默认语言只写多语言表，响应为主表旧值）", example = "双十一活动指南（修订版）")
	public String title;

	@Schema(description = "作者（同 title 文本键规则；非默认语言只写多语言表）", example = "运营小编")
	public String author;

	@Schema(description = "摘要（同 title 文本键规则；非默认语言只写多语言表）", example = "活动时间与参与方式一览")
	public String summary;

	@Schema(
			description = "排序（Boolean true/非 0 数值/非 0 数字字符串才生效，转 int 与库值（null 视 0）不同才更新；"
					+ "非数字字符串**静默忽略**；0/\"0\"/false 不生效（无法置 0）",
			example = "10")
	public Object sort;

	@Schema(description = "分享图片 URL（文本键规则）", example = "https://cdn.example.com/images/article-share.jpg")
	public String share_image_url;

	@Schema(description = "文章封面 URL（文本键规则）", example = "https://cdn.example.com/images/article-cover.jpg")
	public String image_url;

	@Schema(description = "文章类型（文本键规则；如 general/bring，字符串原样）", example = "general")
	public String article_type;

	@Schema(
			description = "发布状态（键出现即处理：null/false/数值 0/空白/\"false\"（忽略大小写）→ false 且 release_time=0；"
					+ "**其余（含字符串 \"0\"）→ true 且 release_time=当前 Unix 秒**；与库值有差异才更新",
			example = "true")
	public Object release_status;

	@Schema(description = "作者头像 URL（文本键规则）", example = "https://cdn.example.com/images/avatar.jpg")
	public String head_portrait;

	@Schema(
			description = "文章栏目 id（Boolean true/非 0 数值/非 0 数字字符串才生效，转 Long 差异比较；"
					+ "非数字字符串静默忽略；不校验栏目存在",
			example = "5")
	public Object category_id;

	@Schema(
			description = "地区编号集合（非空数组/Map/非空非 \"0\" 字符串/非 0 数值/true 才生效；JSON 序列化与库串不同才更新；"
					+ "与 regions 同传时触发地区回填）",
			example = "[\"310000\",\"310100\",\"310115\"]")
	public Object regions_id;

	@Schema(
			description = "地区名称集合（同 regions_id 有效值规则；**与 regions_id 同传时前 3 项依次回填 province/city/area**；"
					+ "normalize 后恰 2 项时 area 置空串；非默认语言只写多语言表）",
			example = "[\"上海市\",\"上海市\",\"浦东新区\"]")
	public Object regions;

	@Schema(
			description = "语言标签（非白名单但参与语言解析：merged 中 country_code 优先（body 覆盖 query），"
					+ "缺省 Accept-Language/默认语言；非默认语言时 title/summary/content/author/province/city/area/regions "
					+ "不写主表、译值写 companys_article 多语言表）",
			example = "zh-CN")
	public String country_code;
}