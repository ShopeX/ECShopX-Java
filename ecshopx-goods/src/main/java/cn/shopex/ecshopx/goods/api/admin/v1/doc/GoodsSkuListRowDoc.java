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
import java.util.List;

/**
 * 仅 OpenAPI 文档；SKU 列表行（allOf 管理端商品列表行 GoodsItemsAdminListRow + SKU 模式/供应商 wire 条件键）。
 * 证据：{@code GoodsItemsListFacadeService.listSku}——
 * SKU 模式（is_sku=true）两路径均经 {@code DistributorItemsListSkuSpecApplier.apply}：
 * 附 item_spec（items_rel_attributes attribute_type=item_spec，按 spec_id 去重取最后关联行；
 * {@code ItemsRelAttrValuesQueryService.assemble} itemSpecNested 值）、item_spec_desc（"spec_name:spec_value_name" 逗号拼接，无规格 ""），
 * nospec 归一 boolean、item_type 空回落 services、default_item_id≤0 回落 item_id。
 * 平台路径另经 {@code ItemsSkuListAssembler.applyTypeLabels}（type_labels）；供应商路径不调用且 wire 移除 type_labels。
 * 供应商路径（operate_source=supplier）经 {@code SupplierAdminItemsListWireMapper.apply}：
 * 移除 type_labels/promotion_activity/activity_price/data_source/delivery_time/is_taobao/supplier_item_id/itemId/consumeType/itemBn/companyId；
 * ID/数值标量 → 字符串（null 保留 null），boolean → "0"/"1"（is_point/sales/start_num 可 null），
 * pics → 原始 JSON 串（空白 → null），附 supplier_goods_bn/is_sync_platform，main_item_id → 字符串（0 → "0"），item_cat_id → 字符串数组；
 * 药品 17 条件键仅非 SKU 模式的供应商路径应用（SKU 模式供应商分支不调用 applyMedicineDataToRows）。
 */
@Schema(
		name = "GoodsSkuListRow",
		description =
				"SKU 列表行（基础行 + 富化见 GoodsItemsAdminListRow；SKU 模式附 item_spec/item_spec_desc；"
						+ "供应商路径标量字符串化并移除 type_labels 等键，见类说明）",
		allOf = {GoodsItemsAdminListRowDoc.class})
public class GoodsSkuListRowDoc {

	@Schema(description = "规格列表（**SKU 模式条件键**：items_rel_attributes item_spec 关联，按 spec_id 去重；无规格 []）")
	public List<GoodsSkuListSpecDoc> item_spec;

	@Schema(
			description = "规格描述（**SKU 模式条件键**：\"spec_name:spec_value_name\" 逗号拼接；无规格 \"\"）",
			example = "颜色:红色,尺码:L")
	public String item_spec_desc;

	@Schema(description = "供应商产品编号（**供应商路径 wire 键**：supplier_items.supplier_goods_bn，可 null）", nullable = true)
	public String supplier_goods_bn;

	@Schema(
			description = "是否已同步平台（**供应商路径 wire 键**：supplier_items.is_sync_platform，数值字符串；null 保留）",
			example = "1",
			nullable = true)
	public Object is_sync_platform;

	@Schema(name = "GoodsSkuListSpec", description = "SKU 规格行（itemSpecNested 值；custom 值优先于属性值名）")
	public static class GoodsSkuListSpecDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "规格属性 ID（items_attributes.attribute_id；缺失回落 \"-\" 名）", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID（items_attribute_values.attribute_value_id；无值 0）", example = "10")
		public Long spec_value_id;

		@Schema(description = "规格名（属性主档名；缺失 \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（关联行 custom_attribute_value；无自定义 null）", nullable = true)
		public String spec_custom_value_name;

		@Schema(description = "规格值展示名（自定义优先，否则属性值；缺失 \"\"）", example = "红色")
		public String spec_value_name;

		@Schema(description = "商品规格图 URL 列表（关联行 image_url 解析；无 []）")
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（商品图优先，否则属性值图；无 \"\"）", example = "")
		public String spec_image_url;
	}
}