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
 * 仅 OpenAPI 文档；更新文章栏目请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ArticleCategoryController.updateCategory}（**全部 query 参数并入 merged，body 覆盖**）→
 * {@code ArticleCategoryUpdateService.updateCategory}（8 键白名单，逐键差异比较才更新）。
 */
@Schema(
		name = "CompanysArticleCategoryUpdateBody",
		description =
				"更新栏目请求体（8 白名单键均可选 + country_code 语言选择；键出现且有效值才更新；"
						+ "非默认语言时 category_name 不写主表、仅写多语言表）")
public class CompanysArticleCategoryUpdateBodyDoc {

	@Schema(description = "栏目名称（trim 后有效值且与库值不同才更新；非默认语言剥离主表更新、写多语言表）", example = "行业新闻")
	public String category_name;

	@Schema(description = "父栏目 id（Number/数字字符串；非法报「parent_id 格式错误」HTTP 200+422；不校验父存在/环路）", example = "0")
	public Object parent_id;

	@Schema(description = "栏目层级（Number/数字字符串；非法报「category_level 格式错误」）", example = "1")
	public Object category_level;

	@Schema(description = "路径（有效值且不同才更新；字符串原样，不校验一致性）", example = "0,5")
	public String path;

	@Schema(
			description = "排序（Boolean→1/0；Number/数字字符串 BigDecimal 向下取整；空串按 0；"
					+ "Map/List/0x 前缀/非数字报「排序必须为数字类型」HTTP 200+422）",
			example = "10")
	public Object sort;

	@Schema(description = "创建时间（Unix 秒；Number/数字字符串；非法报「created 格式错误」；可直写覆盖）", example = "1700000000")
	public Object created;

	@Schema(description = "更新时间（Unix 秒；同 created 规则，非法报「updated 格式错误」）", example = "1700086400")
	public Object updated;

	@Schema(description = "栏目类型（有效值且不同才更新；字符串原样如 bring）", example = "bring")
	public String category_type;

	@Schema(
			description = "语言标签（可选；非白名单但参与语言解析：非默认语言时主表剥离 category_name，"
					+ "译名写 companys_article_category 多语言表；缺省取请求语言/默认语言）",
			example = "zh-CN")
	public String country_code;
}