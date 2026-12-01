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
 * 仅 OpenAPI 文档；商品排序请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.setItemsSort}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * item_id 经 readRequiredLong(merged)（缺失/非数字 → 包装 422「item_id 缺失或无效」）；
 * sort 经 parseRequiredSort（null/非数字/负数/超 int/非整数值小数 → 包装 422「请填写排序编号」；范围 0–Integer.MAX_VALUE）；
 * operate_source 可选（trim 后精确 "supplier" → 供应商分支）。
 * {@code ItemsSortUpdateService.setItemsSort}：行不存在/他公司 → 包装 422「请确认您的商品信息后再提交。」；
 * 平台更新 items.sort；supplier 更新 supplier_items.sort + updated，goods_id>0 时置 is_sync_platform=0。
 */
@Schema(
		name = "GoodsItemsSortSetBody",
		description = "商品排序请求体（item_id/sort 必填；operate_source 可选；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsSortSetBodyDoc {

	@Schema(
			description = "商品 SKU ID（必填；数字/数字串；缺失/null/非数字 → 包装 422「item_id 缺失或无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "101")
	public Object item_id;

	@Schema(
			description = "排序编号（必填；0–2147483647 整数；null/非数字/负数/超 int/非整数值小数 → 包装 422「请填写排序编号」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object sort;

	@Schema(
			description = "操作来源（可选；trim 后精确 \"supplier\" → 供应商分支（更新 supplier_items 并置 is_sync_platform=0）；其余值走平台 items）",
			example = "supplier")
	public String operate_source;
}