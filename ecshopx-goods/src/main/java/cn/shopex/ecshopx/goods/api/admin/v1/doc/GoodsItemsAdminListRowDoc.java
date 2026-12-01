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
 * 仅 OpenAPI 文档；管理端商品列表行（allOf 基础行 GoodsItemsListRow + 富化覆盖/条件键）。
 * 证据：{@code GoodsItemsListFacadeService.list} → {@code GoodsItemsListEnrichmentService.enrichAll}
 * （tagList/distributor_name/operator_name/supplier_name/commission_ratio/itemMainCatName/item_cat_id/itemCatName/goods_brand 回填）、
 * {@code GoodsItemsListPromotionEnrichmentService.doEnrich}（promotion_activity/activity_price，平台路径）、
 * {@code ItemsMedicineService.applyMedicineDataToRows}（17 药品条件键）、
 * {@code ItemsListQueryRepository.dealListStore}（非 SKU 模式 store 按 goods_id 汇总）、
 * 供应商路径 {@code toRowFromSupplier} 附 main_item_id。
 */
@Schema(name = "GoodsItemsAdminListRow", allOf = {GoodsItemsListRowDoc.class})
public class GoodsItemsAdminListRowDoc {

	@Schema(description = "库存（非 SKU 模式按 goods_id 汇总多规格库存；SKU 模式为单行库存；供应商无汇总 → 0）", example = "100")
	public Long store;

	@Schema(description = "商品标签列表（enrichAll：items_rel_tags + items_tags；无标签 []）")
	public List<GoodsItemsTagDoc> tagList;

	@Schema(description = "店铺名（enrichAll：distributor_id>0 且查到名称 → {name,distributor_id:字符串}；否则 []）")
	public Object distributor_name;

	@Schema(description = "操作员名（enrichAll：supplier_id>0 → 操作员 username；否则 \"\"）", example = "")
	public String operator_name;

	@Schema(description = "供应商名（enrichAll：supplier_id>0 → supplier_name；否则 \"\"）", example = "")
	public String supplier_name;

	@Schema(description = "佣金比例（enrichAll：SPU type=goods 百分比展示值 0–100，÷100 回显两位小数；无配置 0）", example = "10.00")
	public Number commission_ratio;

	@Schema(description = "主类目名（enrichAll：item_category 数字 → 分类名；否则 \"\"）", example = "")
	public String itemMainCatName;

	@Schema(description = "销售分类 ID 列表（enrichAll：items_rel_cats；供应商路径取 category_json；无 []）")
	public List<Long> item_cat_id;

	@Schema(description = "销售分类名列表（enrichAll：\"[分类名]\" 方括号包裹；无 []）", example = "[\"服装\"]")
	public List<String> itemCatName;

	@Schema(description = "促销活动（平台路径 doEnrich：进行中活动标签，activity_price 倒序；店铺/人群 scope 过滤；无 []）")
	public List<GoodsItemsPromotionActivityDoc> promotion_activity;

	@Schema(description = "活动价（单位分；平台路径命中活动价标签类型时写入；否则 null）", example = "9000", nullable = true)
	public Long activity_price;

	@Schema(description = "关联主商品 ID（**供应商路径条件键**：toRowFromSupplier 附 main_item_id）", example = "0")
	public Long main_item_id;

	@Schema(description = "药品类型（条件键：items_medicine 行存在时出现，下同）", example = "0", nullable = true)
	public Integer medicine_type;

	@Schema(description = "通用名（药品条件键）", example = "", nullable = true)
	public String common_name;

	@Schema(description = "剂型（药品条件键）", example = "", nullable = true)
	public String dosage;

	@Schema(description = "规格（药品条件键）", example = "", nullable = true)
	public String spec;

	@Schema(description = "包装规格（药品条件键）", example = "", nullable = true)
	public String packing_spec;

	@Schema(description = "生产厂家（药品条件键）", example = "", nullable = true)
	public String manufacturer;

	@Schema(description = "批准文号（药品条件键）", example = "", nullable = true)
	public String approval_number;

	@Schema(description = "单位（药品条件键）", example = "", nullable = true)
	public String unit;

	@Schema(description = "是否处方药（药品条件键，0否/1是）", example = "0", nullable = true)
	public Integer medicine_is_prescription;

	@Schema(description = "特殊通用名（药品条件键）", example = "", nullable = true)
	public String special_common_name;

	@Schema(description = "特殊规格（药品条件键）", example = "", nullable = true)
	public String special_spec;

	@Schema(description = "药品审核状态（药品条件键）", example = "1", nullable = true)
	public Integer medicine_audit_status;

	@Schema(description = "药品审核原因（药品条件键）", example = "", nullable = true)
	public String medicine_audit_reason;

	@Schema(description = "药品商品类型（药品条件键，缺省 normal）", example = "normal", nullable = true)
	public String medicine_item_type;

	@Schema(description = "用法提示（药品条件键）", example = "", nullable = true)
	public String use_tip;

	@Schema(description = "症状（药品条件键）", example = "", nullable = true)
	public String symptom;

	@Schema(description = "最大数量（药品条件键）", example = "0", nullable = true)
	public Integer max_num;

	@Schema(name = "GoodsItemsTag", description = "商品标签（items_rel_tags + items_tags；tag 缺失时各键回落空值）")
	public static class GoodsItemsTagDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "标签 ID", example = "1")
		public Long tag_id;

		@Schema(description = "标签名（缺失 \"\"）", example = "热销")
		public String tag_name;

		@Schema(description = "标签颜色（缺失 \"\"）", example = "#FF0000")
		public String tag_color;

		@Schema(description = "字体颜色（缺失 \"\"）", example = "#FFFFFF")
		public String font_color;

		@Schema(description = "描述（缺失 null）", nullable = true)
		public String description;

		@Schema(description = "店铺 ID（缺失 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "前台显示（缺失 0）", example = "0")
		public Integer front_show;

		@Schema(description = "标签图标（缺失 null）", nullable = true)
		public String tag_icon;

		@Schema(description = "创建时间（Unix 秒，缺失 null）", example = "1700000000", nullable = true)
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，缺失 null）", example = "1700000000", nullable = true)
		public Integer updated;
	}

	@Schema(name = "GoodsItemsPromotionActivity", description = "促销活动标签（promotions_items_tag；键按非空条件出现）")
	public static class GoodsItemsPromotionActivityDoc {

		@Schema(description = "活动 ID（非空时出现）", example = "1")
		public Long promotion_id;

		@Schema(description = "标签类型（如 limited_time_sale/member_preference 等）", example = "limited_time_sale")
		public String tag_type;

		@Schema(description = "活动价（单位分；非空时出现）", example = "9000")
		public Long activity_price;

		@Schema(description = "开始时间（Unix 秒；非空时出现）", example = "1700000000")
		public Integer start_time;

		@Schema(description = "结束时间（Unix 秒；非空时出现）", example = "1700086400")
		public Integer end_time;

		@Schema(description = "商品 ID（非空时出现）", example = "101")
		public Long item_id;
	}
}