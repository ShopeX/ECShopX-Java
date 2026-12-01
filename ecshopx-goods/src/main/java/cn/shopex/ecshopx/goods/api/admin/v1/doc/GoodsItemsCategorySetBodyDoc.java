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
 * 仅 OpenAPI 文档；商品分类请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.setItemsCategory}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * {@code parseRequiredItemOrCategoryIdsForSetItemsCategory}：item_id/category_id 均必填，多形态（数字 → 单值；数字串 → 单值；
 * 集合 → Number/数字串元素）；null/空白串/空集合/非法元素/非数字 → 包装 422「请选择商品和分类的数据」。
 * {@code ItemsRelCatsWriteService.setItemsCategoryBatch}（事务）：先删 itemIds 既有分类关联，再插 item×category 笛卡尔积
 * （category_id ≤0/null 跳过；插入失败/持久化异常 → 商品关联分类出错，请检查后重试）。
 */
@Schema(
		name = "GoodsItemsCategorySetBody",
		description = "商品分类请求体（item_id/category_id 必填；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsCategorySetBodyDoc {

	@Schema(
			description = "商品 ID 列表（必填；多形态：数字 → 单值；数字串 → 单值；数组 → Number/数字串元素；null/空白/空数组/非法元素 → 包装 422「请选择商品和分类的数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[101,102]")
	public Object item_id;

	@Schema(
			description = "分类 ID 列表（必填；多形态同 item_id；null/空白/空数组/非法元素 → 包装 422「请选择商品和分类的数据」；≤0/null 元素插入时跳过）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[10,11]")
	public Object category_id;
}