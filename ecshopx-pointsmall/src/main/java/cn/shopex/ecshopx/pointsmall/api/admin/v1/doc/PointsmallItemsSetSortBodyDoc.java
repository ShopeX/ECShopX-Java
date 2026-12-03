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
 * 仅 OpenAPI 文档；更新商品排序请求体（ItemsController.setItemsSort:1308，JSON CT → query+body 覆盖，否则 body 优先）。
 * 仅读 2 键（均必填）：item_id（Number/parseLong，null/非数字 → 422「item_id 缺失或无效」）；
 * sort（**0 ≤ 整数 ≤ Integer.MAX_VALUE**，小数须整值；null/空白/负数/越界/非数字 → 422「请填写排序编号」）。
 * 服务层查无/公司不符 → Resource「请确认您的商品信息后再提交。」嵌入 422。
 */
@Schema(name = "PointsmallItemsSetSortBody")
public class PointsmallItemsSetSortBodyDoc {

	@Schema(description = "商品 ID（**必填**；Number/数字字符串；null/非数字 → 嵌入 422「item_id 缺失或无效」；查无/公司不符 → 422「请确认您的商品信息后再提交。」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object item_id;

	@Schema(description = "排序编号（**必填**；0 ≤ 整数 ≤ Integer.MAX_VALUE，小数须整值；违规 → 嵌入 422「请填写排序编号」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object sort;
}