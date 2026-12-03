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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新商品分类请求体（ItemsController.setItemsCategory:419，JSON CT → query+body 覆盖，否则 body 优先）。
 * 仅读 2 键（均必填，parseRequiredItemOrCategoryIdsForSetItemsCategory:436-480）：
 * item_id / category_id——Number 单值 / 数字字符串单值 / 非空集合（元素 Number 或数字字符串）；
 * null/空白/空集合/非数字元素/其他类型 → 422「请选择商品和分类的数据」。
 * 服务层（setItemsCategoryTransactional:62-95）：先删 itemIds 全部旧关联，再逐 item×category 插入（catId≤0 跳过）；
 * 插入 0 行/持久化异常 → Resource「商品关联分类出错，请检查后重试」嵌入 422（事务回滚）。
 */
@Schema(name = "PointsmallItemsSetCategoryBody")
public class PointsmallItemsSetCategoryBodyDoc {

	@Schema(description = "商品 ID（**必填**；Number/数字字符串单值或非空数组；非法 → 嵌入 422「请选择商品和分类的数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "[1]")
	public Object item_id;

	@Schema(description = "分类 ID（**必填**；同 item_id 解析；≤0 元素服务层跳过；逐 item×category 全删全插）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object category_id;
}