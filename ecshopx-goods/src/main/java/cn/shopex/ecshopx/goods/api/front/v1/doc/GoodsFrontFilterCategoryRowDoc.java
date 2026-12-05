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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；main_category_list 元素（ItemsCategoryRepository.getTopByChildrenId → toCategoryFilterRow，三级上溯取顶级）。
 */
@Schema(name = "GoodsFrontFilterCategoryRow", description = "顶级主类目行（5 固定键）")
public class GoodsFrontFilterCategoryRowDoc {

	@Schema(description = "分类 id", example = "1")
	public Long category_id;

	@Schema(description = "分类名", example = "服装")
	public String category_name;

	@Schema(description = "是否主类目（0/1 Integer）", example = "1")
	public Integer is_main_category;

	@Schema(description = "父分类 id（null → 0）", example = "0")
	public Long parent_id;

	@Schema(description = "排序（null → 0）", example = "0")
	public Long sort;
}
