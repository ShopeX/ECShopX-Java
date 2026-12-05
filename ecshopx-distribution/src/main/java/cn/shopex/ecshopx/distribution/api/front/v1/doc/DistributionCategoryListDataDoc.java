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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺分类分页 data（恒 2 键 total_count int/list）。查询 company_id + category_name LIKE（**代码双重 % 包裹**：escapeSqlLike 后再由 MyBatis-Plus like 补 % → 实际 %%kw%%），created DESC。
 */
@Schema(name = "DistributionCategoryListData")
public class DistributionCategoryListDataDoc {

	@Schema(description = "总条数（int）", example = "1")
	public Integer total_count;

	@Schema(description = "分类行数组（6 键）")
	@ArraySchema(schema = @Schema(implementation = DistributionCategoryRowDoc.class))
	public List<Object> list;
}
