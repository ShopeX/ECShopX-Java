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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新标签分类成功行（恒 6 键）。
 * 证据：{@code TagsCategoryCreateService.toSnakeRow}（:235-244）——更新后 selectOne 回读 refreshed 逐键写入。
 * **category_id/company_id 为字符串（String.valueOf）**，与详情行（JSON number）不同；
 * sort null → 1（int）；created/updated 为 Integer Unix 秒（updated nullable）。
 */
@Schema(name = "MemberTagCategoryUpdateRow")
public class MemberTagCategoryUpdateRowDoc {

	@Schema(description = "标签分类主键 ID（**字符串**，String.valueOf）", example = "1")
	public String category_id;

	@Schema(description = "更新后的标签分类名称", example = "高价值分类")
	public String category_name;

	@Schema(description = "排序（null → 1，int）", example = "1")
	public Integer sort;

	@Schema(description = "公司 ID（**字符串**，String.valueOf）", example = "1")
	public String company_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；nullable）", example = "1700000000")
	public Integer updated;
}