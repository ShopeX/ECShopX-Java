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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；Web 菜单项排序数组元素（{id,sort}；非对象元素/无 id 跳过；sort 缺失/非法 → 0；同 id 后者覆盖）。
 */
@Schema(name = "ThemeWebMenuItemSortPair")
public class ThemeWebMenuItemSortPairDoc {

	@Schema(description = "菜单项ID（asLong；缺失/null 跳过该元素）", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
	public Long id;

	@Schema(description = "排序值（asInt 缺省 0）", example = "1")
	public Integer sort;
}
