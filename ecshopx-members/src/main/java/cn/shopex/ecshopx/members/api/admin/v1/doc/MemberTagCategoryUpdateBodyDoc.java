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
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新标签分类请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code TagsCategoryController.updateTagsCategory}（:364-424）merged=query+body（body 覆盖；relTagIds 逗号串预拆分为数组）+
 * {@code TagsCategoryCreateService.updateTagsCategory}（:88-140）。读取 3 键：
 * category_name（必填；空白 → 422「分类名称必填」）、
 * sort（可选；键存在且非 null 才尝试解析：Long.parseLong(trim)，空白/非数字 → null → 不更新 sort 列）、
 * relTagIds（可选；数组/逗号串/数字 → 去重 long>0，非法元素忽略；显式存在〔relTagIdsLookPresent〕且归一化非空 →
 * UPDATE members_tags.category_id 为当前分类（仅本公司标签，不校验标签原分类））。
 * company_id 由 JWT 注入（≤0 → 422「缺少企业id」防御分支）。双通道：query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MemberTagCategoryUpdateBody",
		description = "更新标签分类请求体（category_name 必填；sort/relTagIds 可选）")
public class MemberTagCategoryUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签分类名称（必填；trim 非空，否则 422「分类名称必填」）",
			example = "高价值分类")
	public String category_name;

	@Schema(description = "排序（可选；键存在且非 null 才解析：空白/非数字 → 不更新 sort 列）", example = "1")
	public Long sort;

	@Schema(
			description = "关联标签 ID（可选；数组/逗号串/数字 → 去重 long>0；显式存在且非空 → 将本公司这些标签的 category_id 批量改为当前分类）",
			example = "[1,2]")
	public List<Long> relTagIds;
}