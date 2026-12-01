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
 * 仅 OpenAPI 文档；导购分润获取行（allOf 基础行 GoodsItemsListRow + 富化 + 分润/药品嵌套键）。
 * 证据：{@code ItemsProfitQueryService.getItemsProfit} →
 * {@code GoodsItemsListFacadeService.buildAdminPlatformSkuListForMemberPrice}（toRow + default_item_id 归一 + item_spec/item_spec_desc
 * + type_labels + 多语言 + enrichAll + 药品平铺键）；随后 {@code removeFlatMedicineKeys} **移除 17 个药品平铺键**，
 * is_medicine=1 且药品行存在 → 嵌套 medicine_data（19 键）；ItemsProfit 行存在 → profit_type（int，非法 → 分润类型数据损坏）
 * + profit_conf JSON 的 profit/popularize_profit → profit_conf_profit/profit_conf_popularize_profit（BigDecimal，非法 → 分润配置数据损坏；缺省/null 键省略）。
 * 富化键语义同 GoodsItemsAdminListRow（tagList/distributor_name/operator_name/supplier_name/commission_ratio/itemMainCatName/item_cat_id/itemCatName/promotion_activity/activity_price）。
 */
@Schema(name = "GoodsProfitListRow", allOf = {GoodsItemsListRowDoc.class})
public class GoodsProfitListRowDoc {

	@Schema(description = "商品标签列表（enrichAll：items_rel_tags + items_tags；无标签 []）")
	public List<GoodsItemsAdminListRowDoc.GoodsItemsTagDoc> tagList;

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

	@Schema(description = "销售分类 ID 列表（enrichAll：items_rel_cats；无 []）")
	public List<Long> item_cat_id;

	@Schema(description = "销售分类名列表（enrichAll：\"[分类名]\" 方括号包裹；无 []）", example = "[\"服装\"]")
	public List<String> itemCatName;

	@Schema(description = "促销活动（enrichAll 平台路径：进行中活动标签，activity_price 倒序；无 []）")
	public List<GoodsItemsAdminListRowDoc.GoodsItemsPromotionActivityDoc> promotion_activity;

	@Schema(description = "活动价（单位分；命中活动价标签类型时写入；否则 null）", example = "9000", nullable = true)
	public Long activity_price;

	@Schema(description = "规格列表（item_spec 属性关系组装，键见 GoodsProfitSpec；无规格 []）")
	public List<GoodsProfitSpecDoc> item_spec;

	@Schema(description = "规格描述（spec_name:spec_value_name 逗号拼接；无规格 \"\"）", example = "颜色:白色,尺码:XL")
	public String item_spec_desc;

	@Schema(description = "药品数据嵌套（**条件键**：is_medicine=1 且药品行存在；同时移除 17 个药品平铺键）")
	public GoodsProfitMedicineDataDoc medicine_data;

	@Schema(description = "分润类型（**条件键**：ItemsProfit 行存在；0 配置/1 主类目/2 比例/3 金额；库值非法 → 包装 422「分润类型数据损坏」）", example = "0")
	public Integer profit_type;

	@Schema(description = "分润配置-导购分润（**条件键**：profit_conf JSON.profit 数字/数字串；缺省/null 省略；非法 → 包装 422「分润配置数据损坏」）", example = "10.00")
	public Number profit_conf_profit;

	@Schema(description = "分润配置-推广分润（**条件键**：profit_conf JSON.popularize_profit 数字/数字串；缺省/null 省略；非法 → 包装 422「分润配置数据损坏」）", example = "5.00")
	public Number profit_conf_popularize_profit;

	@Schema(name = "GoodsProfitSpec", description = "分润列表规格项（item_spec 属性关系；自定义值名优先）")
	public static class GoodsProfitSpecDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "规格属性 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "2")
		public Long spec_value_id;

		@Schema(description = "规格名（属性缺失 \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（无自定义 null）", nullable = true)
		public String spec_custom_value_name;

		@Schema(description = "规格值名（自定义优先，否则属性值；缺失 \"\"）", example = "白色")
		public String spec_value_name;

		@Schema(description = "商品规格图 URL 列表（无 []）")
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（商品图优先，否则属性值图；无 \"\"）", example = "")
		public String spec_image_url;
	}

	@Schema(name = "GoodsProfitMedicineData", description = "药品数据嵌套（items_medicine 行；19 键）")
	public static class GoodsProfitMedicineDataDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "药品类型", example = "0")
		public Integer medicine_type;

		@Schema(description = "通用名", example = "阿莫西林胶囊")
		public String common_name;

		@Schema(description = "剂型", example = "胶囊剂")
		public String dosage;

		@Schema(description = "规格", example = "0.25g*24粒")
		public String spec;

		@Schema(description = "包装规格", example = "盒")
		public String packing_spec;

		@Schema(description = "生产厂家", example = "某某制药")
		public String manufacturer;

		@Schema(description = "批准文号", example = "国药准字H00000000")
		public String approval_number;

		@Schema(description = "单位", example = "盒")
		public String unit;

		@Schema(description = "是否处方药（0否/1是）", example = "1")
		public Integer is_prescription;

		@Schema(description = "特殊通用名", example = "")
		public String special_common_name;

		@Schema(description = "特殊规格", example = "")
		public String special_spec;

		@Schema(description = "药品审核状态", example = "1")
		public Integer audit_status;

		@Schema(description = "药品审核原因", example = "")
		public String audit_reason;

		@Schema(description = "药品商品类型（缺省 normal）", example = "normal")
		public String item_type;

		@Schema(description = "用法提示", example = "")
		public String use_tip;

		@Schema(description = "症状", example = "")
		public String symptom;

		@Schema(description = "最大数量", example = "0")
		public Integer max_num;
	}
}