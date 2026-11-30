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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；活动商品列表「头行」（list 元素，按 goods_id 分组）。继承 {@link ActivityItemListSpecItemDoc} 的 22 基础列 + item_spec_desc，
 * 另追加多规格专属 spec_items / total_item_spec。
 * 证据：{@code EmployeePurchaseActivityItemListService.getActivityItemList}（:149-181）多规格头行 put spec_items（子行数组）、
 * total_item_spec（itemsMapper.selectCount）；distributor_id>0 时覆写 store。单规格头行无 spec_items/total_item_spec/item_spec_desc。
 */
@Schema(name = "ActivityItemListRow")
public class ActivityItemListRowDoc extends ActivityItemListSpecItemDoc {

	@ArraySchema(
			schema = @Schema(implementation = ActivityItemListSpecItemDoc.class),
			arraySchema = @Schema(description = "多规格子 SKU 行数组（仅多规格头行；元素为基础列 + item_spec_desc，不含 spec_items/total_item_spec）"))
	public List<ActivityItemListSpecItemDoc> spec_items;

	@Schema(description = "该 goods 的规格总数（仅多规格头行；itemsMapper.selectCount）", example = "3", nullable = true)
	public Long total_item_spec;
}