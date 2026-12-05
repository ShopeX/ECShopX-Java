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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购活动商品列表行（allOf 基础 22 键 + 条件 spec_items/total_item_spec）。
 * 按 goods_id 聚合：首行为主行，后续同 SPU 行进入 spec_items；多规格判定 nospec false/0（isMultiSpec）。
 */
@Schema(name = "EmployeeActivityItemsListRow", allOf = {EmployeeActivityItemsListSpecRowDoc.class})
public class EmployeeActivityItemsListRowDoc {

	@Schema(description = "多规格 SKU 行（**条件键**：nospec=false/0 才输出；元素=基础 22 键行拷贝，首元素为主行自身）")
	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = EmployeeActivityItemsListSpecRowDoc.class))
	public java.util.List<Object> spec_items;

	@Schema(description = "该产品 SKU 总数（**条件键**：多规格才输出；items 按 company_id+goods_id COUNT）", example = "3")
	public Long total_item_spec;
}
