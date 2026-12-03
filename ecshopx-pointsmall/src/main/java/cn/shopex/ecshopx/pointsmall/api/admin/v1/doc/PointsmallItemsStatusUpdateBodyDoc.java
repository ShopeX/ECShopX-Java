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
 * 仅 OpenAPI 文档；设置商品状态请求体（ItemsController.batchUpdateItemStatus:1277，JSON CT → query+body 覆盖，否则 body 优先）。
 * 仅读 2 键（PointsmallItemsBatchStatusUpdateService.updateFromMerged:46-60）：
 * items（**必填**：List 或 JSON 数组字符串；null/空白/空集合 → 422「未指定商品」；非数组/解析失败 → 422「items 格式错误」；
 * 元素非对象 → 422「商品id必填」；**JSON 字符串 "[]" 空数组 → 无操作成功**；元素 goods_id 必填 parseLong，否则 422「商品id必填」）；
 * status（**必填** trim 后 onsale/instock，否则 422「状态必填,且必须是 onsale 或 instock 」〔尾部空格原文〕）。
 * 按 company_id+goods_id 批量 UPDATE approve_status（**商品组维度，覆盖全部 SKU**；查无静默 0 行）。
 */
@Schema(name = "PointsmallItemsStatusUpdateBody")
public class PointsmallItemsStatusUpdateBodyDoc {

	@Schema(description = "商品数组（**必填**；List 或 JSON 数组字符串；元素对象 goods_id 必填 parseLong；"
			+ "null/空白/空集合 → 422「未指定商品」；非数组 → 422「items 格式错误」；JSON \"[]\" → 无操作成功）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"goods_id\":1}]")
	public Object items;

	@Schema(description = "目标状态（**必填**；trim 后仅 onsale/instock，否则 422「状态必填,且必须是 onsale 或 instock 」）",
			requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"onsale", "instock"}, example = "onsale")
	public Object status;
}