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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；标签行内改排序请求体。
 * 证据：{@code ItemsTagsController.updateTagSort}——sort 缺失/null 回落 0；数字/数字串取整数值；非数字 → 包装 422「排序参数无效」。
 */
@Schema(name = "GoodsTagsSortBody", description = "标签改排序入参（sort 越大越靠前）")
public class GoodsTagsSortBodyDoc {

	@Schema(description = "排序值（越大越靠前；缺失/null 回落 0；非数字 → 包装 422「排序参数无效」）", example = "10", nullable = true)
	public Integer sort;
}
