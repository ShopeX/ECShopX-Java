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
 * 仅 OpenAPI 文档；文章栏目树节点（{@code ArticleCategoryQueryService.getTree}）：
 * 8 实体键 + level + 条件 category_name_lang（有多语言行才出现）+ 条件 children
 * （根节点恒有；非根仅有子节点时出现；元素同构，ref 防自引用）。
 * 排序：sort 倒序 → created 升序 → category_id 升序；单页最多 1000 行。
 */
@Schema(name = "CompanysArticleCategoryNode", description = "文章栏目树节点（9 键 + 条件 category_name_lang/children）")
public class CompanysArticleCategoryNodeDoc {

	@Schema(description = "栏目 id", example = "5")
	public Long category_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "栏目名称（请求语言翻译非空时覆盖）", nullable = true, example = "行业新闻")
	public String category_name;

	@Schema(description = "父栏目 id（null 归 0）", example = "0")
	public Long parent_id;

	@Schema(description = "栏目层级（库值）", nullable = true, example = "1")
	public Integer category_level;

	@Schema(description = "路径", nullable = true, example = "0,5")
	public String path;

	@Schema(description = "排序值（倒序优先）", nullable = true, example = "0")
	public Long sort;

	@Schema(description = "栏目类型（查询条件回显，如 bring）", example = "bring")
	public String category_type;

	@Schema(description = "树深度（根 0，逐层 +1）", example = "0")
	public Integer level;

	@Schema(
			description = "栏目名多语言映射（条件键：存在多语言行才出现；键=语言标签如 zh-CN/en-US，值=译名）",
			example = "{\"zh-CN\":\"行业新闻\",\"en-US\":\"Industry News\"}")
	public Object category_name_lang;

	@io.swagger.v3.oas.annotations.media.ArraySchema(
			schema = @Schema(ref = "#/components/schemas/CompanysArticleCategoryNode"),
			arraySchema = @Schema(description = "子栏目（条件键：根节点恒有（可 []）；非根仅有子时出现；元素同构，ref 防自引用展开）"))
	public List<Object> children;
}