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
 * 仅 OpenAPI 文档；更新文章栏目成功信封，对应
 * {@code ApiResult.ok(ArticleCategoryUpdateService.toColumnNamesData(entity))}：data 10 键
 * （更新后内存实体直映射；非默认语言时 category_name 为主表旧值）。
 */
@Schema(name = "CompanysArticleCategoryUpdateSuccessEnvelope")
public class CompanysArticleCategoryUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后栏目（10 键）")
	public CompanysArticleCategoryUpdateDataDoc data;

	@Schema(name = "CompanysArticleCategoryUpdateData")
	public static class CompanysArticleCategoryUpdateDataDoc {

		@Schema(description = "栏目 id", example = "5")
		public Long category_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "栏目名称（非默认语言更新时为主表旧值）", nullable = true, example = "行业新闻")
		public String category_name;

		@Schema(description = "父栏目 id（null 归 0）", example = "0")
		public Long parent_id;

		@Schema(description = "栏目层级", nullable = true, example = "1")
		public Integer category_level;

		@Schema(description = "栏目类型", nullable = true, example = "bring")
		public String category_type;

		@Schema(description = "路径", nullable = true, example = "0")
		public String path;

		@Schema(description = "排序值", nullable = true, example = "10")
		public Long sort;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700086400")
		public Integer updated;
	}
}