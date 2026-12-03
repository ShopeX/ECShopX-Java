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
 * 仅 OpenAPI 文档；设置商品库存请求体（ItemsController.batchUpdateItemStore:1259，JSON CT → query+body 覆盖，否则 body 优先）。
 * 仅读 1 键 items（PointsmallItemsBatchStoreUpdateService.updateFromMerged:52-65）：
 * **必填** List 或 JSON 数组字符串（null/false/数值 0/空白/空集合 → 422「未指定商品」；非数组/解析失败 → 422「items 格式错误」；
 * 元素非对象 → 422「商品id必填」）。元素 3 键：
 * item_id（**必填正整数**，小数须整值，否则 422「商品id必填」）、
 * store（**必填 0-999999999 整数**，小数须整值，否则 422「库存为0-999999999的整数」）、
 * is_default（可选；Boolean true 或字符串 "true" 忽略大小写 → **SPU 分支：item_id 作 default_item_id 更新全部 SKU + 逐 SKU 写 Redis**；
 * 否则单商品分支：selectById 更新〔查无静默〕+ 写 Redis）。
 */
@Schema(name = "PointsmallItemsStoreUpdateBody")
public class PointsmallItemsStoreUpdateBodyDoc {

	@Schema(description = "商品数组（**必填**；List 或 JSON 数组字符串；元素 {item_id 必填正整数, store 必填 0-999999999 整数, "
			+ "is_default 可选——true 走 SPU 分支按 default_item_id 更新全部 SKU + 逐 SKU Redis；否则单商品更新 + Redis}；"
			+ "null/false/0/空白/空集合 → 422「未指定商品」；非数组 → 422「items 格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"item_id\":1,\"store\":100,\"is_default\":true}]")
	public Object items;
}