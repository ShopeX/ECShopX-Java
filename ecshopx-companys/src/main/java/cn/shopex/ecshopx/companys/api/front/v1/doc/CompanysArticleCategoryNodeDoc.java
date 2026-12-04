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
import io.swagger.v3.oas.annotations.media.ArraySchema;

/**
 * 仅 OpenAPI 文档；文章栏目树节点（基础 8 键 + level 恒写入 + category_name_lang 条件键〔任一语言有译文〕+ children 条件键〔**顶层恒有（可 []）；非顶层仅有子级才出现**〕）。
 * 排序 sort DESC → created ASC → category_id ASC；上限 1000 行；category_name 请求语言译文覆盖；children 自引用用 ref。
 */
@Schema(name = "CompanysArticleCategoryNode")
public class CompanysArticleCategoryNodeDoc {

	@Schema(description = "栏目 id", example = "1")
	public Long category_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "栏目名（请求语言译文覆盖）", example = "帮助中心")
	public String category_name;

	@Schema(description = "父 id（null → 0）", example = "0")
	public Long parent_id;

	@Schema(description = "栏目层级（DB 原值）", nullable = true)
	public Object category_level;

	@Schema(description = "路径（DB 原值）", nullable = true)
	public Object path;

	@Schema(description = "排序值", nullable = true)
	public Object sort;

	@Schema(description = "栏目类型（缺省 bring）", example = "bring")
	public String category_type;

	@Schema(description = "树深度（顶层 0，逐层 +1；恒写入）", example = "0")
	public Integer level;

	@Schema(description = "栏目名语言切片（**条件键：任一语言有非空译文**；{langTag:译文}）", example = "{\"zh-CN\":\"帮助中心\"}")
	public java.util.Map<String, String> category_name_lang;

	@ArraySchema(schema = @Schema(ref = "#/components/schemas/CompanysArticleCategoryNode"), arraySchema = @Schema(description = "子栏目（**顶层恒有可 []；非顶层仅有子级才出现**；同构节点）"))
	public java.util.List<Object> children;
}
