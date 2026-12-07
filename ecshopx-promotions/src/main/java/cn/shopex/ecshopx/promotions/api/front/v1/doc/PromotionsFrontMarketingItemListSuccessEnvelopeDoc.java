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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；满促商品成功信封（标准 ApiResult，promotions front
 * MarketingActivityController.getMarketingActivityItemsList → MarketingActivityItemListService.getActivityItemList
 * (…, onlyIsShowRelRows=true, userId) + 控制器追加 cur）。
 *
 * <p>证据：data 基础 3 键 {total_count,list,activity}；**use_bound 为 null 或 0（全店分支）时另加
 * newFilter / select_tags_list / brand_list**；控制器最后追加 **cur**（公司默认币种）。
 *
 * <p>分支：use_bound=0/null → 全店商品分页；否则按关联 item_type 走 tag/brand/category（tag 分支**不分页**）
 * 或 normal 分页；随后统一按 item_id 取 SKU 行（**内部固定第 1 页、上限 2000**，item_id DESC），
 * 再把活动字段合并进每行。
 *
 * <p>前置失败（onlyIsShowRelRows=true）：活动行缺失 → 422「活动已失效」；
 * 会员人群不匹配 → 422「您不在该活动适用人群内」。
 *
 * <p>副作用：无（只读 SELECT；默认币种读取可能触发币种初始化，见 CompanyDefaultCurrencyService）。
 */
@Schema(
		name = "PromotionsFrontMarketingItemListSuccessEnvelope",
		description = "满促商品成功信封（data 3 基础键 + 全店分支 3 键 + cur）")
public class PromotionsFrontMarketingItemListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "满促商品数据")
	public PromotionsFrontMarketingItemListDataDoc data;

	@Schema(name = "PromotionsFrontMarketingItemListData")
	public static class PromotionsFrontMarketingItemListDataDoc {

		@Schema(description = "商品全量计数（随分支不同来源：全店/normal 分页计数，或 tag/brand/category 过滤计数）", example = "2")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "商品行（SKU 行 + 活动字段合并；item_id DESC；无数据 → []）"),
				schema = @Schema(implementation = PromotionsFrontMarketingItemRowDoc.class))
		public List<PromotionsFrontMarketingItemRowDoc> list;

		@Schema(
				description = "活动信息（**活动行缺失时为空数组 []**，否则为活动对象）")
		public PromotionsFrontMarketingActivityDoc activity;

		@Schema(
				description = "**条件键（仅全店分支 use_bound=0/null）**：固定 {company_id(字符串), distributor_id:0}",
				example = "{\"company_id\":\"38\",\"distributor_id\":0}")
		public Object newFilter;

		@ArraySchema(
				arraySchema = @Schema(description = "**条件键（仅全店分支）**：恒空数组"),
				schema = @Schema(type = "object", implementation = Object.class))
		public List<Object> select_tags_list;

		@Schema(
				description = "**条件键（仅全店分支）**：恒 {total_count:0,list:[]}",
				example = "{\"total_count\":0,\"list\":[]}")
		public Object brand_list;

		@Schema(description = "公司默认币种（无币种行 → {}）")
		public PromotionsFrontMarketingItemCurDoc cur;
	}

	/** cur：{@code CompanyDefaultCurrencyService.toCurResponseMap}，putIfNonNull（null 键省略）。 */
	@Schema(name = "PromotionsFrontMarketingItemCur", description = "默认币种（8 键上限，null 键省略）")
	public static class PromotionsFrontMarketingItemCurDoc {

		@Schema(description = "币种记录 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "币种代码", example = "CNY")
		public String currency;

		@Schema(description = "币种名称", example = "中国人民币")
		public String title;

		@Schema(description = "币种符号", example = "￥")
		public String symbol;

		@Schema(description = "汇率（整值时输出整数）", example = "1")
		public Object rate;

		@Schema(description = "是否默认币种", example = "true")
		public Boolean is_default;

		@Schema(description = "适用平台", example = "0")
		public Integer use_platform;
	}

	/**
	 * 商品行 = SKU 基础行（{@code EmployeePurchaseItemsSkuListService.itemsRowToMap}，多为 null 才省略的条件键）
	 * + 富化（nospec 归一布尔、item_spec/item_spec_desc、type_labels、药品 17 条件键、medicine_data）
	 * + 活动字段合并（{@code mergeActivityFieldsOntoSkuRow}）。
	 */
	@Schema(name = "PromotionsFrontMarketingItemRow", description = "满促商品行（SKU 行 + 富化 + 活动字段）")
	public static class PromotionsFrontMarketingItemRowDoc {

		@Schema(description = "商品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "公司 ID（**被活动值覆盖为字符串**）", example = "38")
		public String company_id;

		@Schema(description = "商品名称（非 null 才出现）", example = "示例商品")
		public String item_name;

		@Schema(description = "上架状态（非 null 才出现）", example = "onsale")
		public String approve_status;

		@Schema(description = "库存（**null → 0**）", example = "100")
		public Integer store;

		@Schema(description = "售价（**分**）", example = "9900")
		public Integer price;

		@Schema(description = "商品图（**JSON 解析后的数组/对象**；空或解析失败 → null）", example = "[\"https://cdn.example.com/1.jpg\"]")
		public Object pics;

		@Schema(description = "市场价（**分**）", example = "19900")
		public Integer market_price;

		@Schema(description = "商品简介（非 null 才出现）", example = "简介")
		public String brief;

		@Schema(description = "商品类型（空 → services）", example = "normal")
		public String item_type;

		@Schema(description = "是否无规格（**归一为布尔**）", example = "true")
		public Boolean nospec;

		@Schema(description = "货品 ID", example = "2001")
		public Long goods_id;

		@Schema(description = "商品分类 key", example = "1-2")
		public String item_category;

		@Schema(description = "商品类型码（0 普通 / 1 跨境）", example = "0")
		public Integer type;

		@Schema(description = "跨境税率（字符串列）", example = "0")
		public String crossborder_tax_rate;

		@Schema(description = "税则 ID", example = "0")
		public Long taxstrategy_id;

		@Schema(description = "税号", example = "0")
		public Integer taxation_num;

		@Schema(description = "原产国 ID", example = "0")
		public Long origincountry_id;

		@Schema(description = "是否药品（0/1）", example = "0")
		public Integer is_medicine;

		@Schema(description = "是否处方药（0/1）", example = "0")
		public Integer is_prescription;

		@Schema(description = "特殊商品类型", example = "normal")
		public String special_type;

		@Schema(description = "品牌 logo（null → 空串）", example = "")
		public String brand_logo;

		@Schema(description = "门店 ID（null → 0）", example = "0")
		public Integer distributor_id;

		@Schema(description = "是否赠品", example = "false")
		public Boolean is_gift;

		@Schema(description = "起购数量", example = "1")
		public Integer start_num;

		@Schema(description = "默认 SKU 商品 ID（≤0 时回填为本行 item_id）", example = "1001")
		public Long default_item_id;

		@Schema(description = "物流库存（**服务写死 0**）", example = "0")
		public Integer logistics_store;

		@ArraySchema(
				arraySchema = @Schema(description = "规格数组（按 spec_id 去重；无规格 → []）"),
				schema = @Schema(implementation = PromotionsFrontMarketingItemSpecDoc.class))
		public List<PromotionsFrontMarketingItemSpecDoc> item_spec;

		@Schema(description = "规格描述（spec_name:spec_value_name 逗号拼接；**null → 空串**）", example = "颜色:红")
		public String item_spec_desc;

		@ArraySchema(
				arraySchema = @Schema(description = "商品类型标签（created DESC；无 → []）"),
				schema = @Schema(implementation = PromotionsFrontMarketingItemTypeLabelDoc.class))
		public List<PromotionsFrontMarketingItemTypeLabelDoc> type_labels;

		@Schema(description = "药品摘要（恒存在；max_num/is_prescription 有值才含对应键，否则 {}）")
		public PromotionsFrontMarketingItemMedicineDataDoc medicine_data;

		// ── 药品条件键（items_medicine 命中该行时才出现，共 17 键） ──

		@Schema(description = "药品类型（**条件键**：药品行命中时出现）", example = "1")
		public Integer medicine_type;

		@Schema(description = "通用名（**条件键**）", example = "示例通用名")
		public String common_name;

		@Schema(description = "剂型（**条件键**）", example = "片剂")
		public String dosage;

		@Schema(description = "规格（**条件键**）", example = "10mg")
		public String spec;

		@Schema(description = "包装规格（**条件键**）", example = "12片/盒")
		public String packing_spec;

		@Schema(description = "生产厂家（**条件键**）", example = "示例药业")
		public String manufacturer;

		@Schema(description = "批准文号（**条件键**）", example = "国药准字H00000000")
		public String approval_number;

		@Schema(description = "单位（**条件键**）", example = "盒")
		public String unit;

		@Schema(description = "是否处方药（**条件键**，药品表值）", example = "0")
		public Integer medicine_is_prescription;

		@Schema(description = "特殊通用名（**条件键**）", example = "")
		public String special_common_name;

		@Schema(description = "特殊规格（**条件键**）", example = "")
		public String special_spec;

		@Schema(description = "药品审核状态（**条件键**）", example = "1")
		public Integer medicine_audit_status;

		@Schema(description = "药品审核原因（**条件键**）", example = "")
		public String medicine_audit_reason;

		@Schema(description = "药品商品类型（**条件键**）", example = "normal")
		public String medicine_item_type;

		@Schema(description = "用法提示（**条件键**）", example = "")
		public String use_tip;

		@Schema(description = "适应症（**条件键**）", example = "")
		public String symptom;

		@Schema(description = "限购数量（**条件键**）", example = "0")
		public Integer max_num;

		// ── 活动字段合并（mergeActivityFieldsOntoSkuRow） ──

		@Schema(description = "活动 ID（**字符串**，来自活动信息）", example = "12")
		public String marketing_id;

		@Schema(description = "活动类型（来自活动信息）", example = "full_discount")
		public String marketing_type;

		@Schema(description = "促销标签（来自活动信息）", example = "满减")
		public String promotion_tag;

		@Schema(description = "活动开始时间（Unix 秒；活动缺失 → null）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "活动结束时间（Unix 秒；活动缺失 → null）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "是否展示（**服务写死 true**）", example = "true")
		public Boolean is_show;

		@Schema(description = "商品简介别名（**= item_name，null → 空串**）", example = "示例商品")
		public String item_brief;

		@Schema(description = "状态（**服务写死布尔 true**，区别于活动对象里的字符串 status）", example = "true")
		public Boolean status;
	}

	/** item_spec 元素：{@code ItemsRelAttrValuesQueryService.assemble} 的 itemSpecNested 值（8 键）。 */
	@Schema(name = "PromotionsFrontMarketingItemSpec", description = "商品规格（8 键）")
	public static class PromotionsFrontMarketingItemSpecDoc {

		@Schema(description = "商品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "规格属性 ID", example = "10")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "100")
		public Long spec_value_id;

		@Schema(description = "规格名（属性缺失 → \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（无 → null）", example = "")
		public String spec_custom_value_name;

		@Schema(description = "规格值名", example = "红")
		public String spec_value_name;

		@ArraySchema(
				arraySchema = @Schema(description = "商品图 URL 数组"),
				schema = @Schema(type = "string", implementation = String.class))
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（可 null）", example = "https://cdn.example.com/spec.jpg")
		public String spec_image_url;
	}

	/** type_labels 元素：{@code ItemsSkuListAssembler.relTypeToLabelMap}（11 键，**camelCase**）。 */
	@Schema(name = "PromotionsFrontMarketingItemTypeLabel", description = "商品类型标签（11 键，camelCase）")
	public static class PromotionsFrontMarketingItemTypeLabelDoc {

		@Schema(description = "商品 ID（**字符串**，可 null）", example = "1001")
		public String itemId;

		@Schema(description = "标签 ID（**字符串**，可 null）", example = "5")
		public String labelId;

		@Schema(description = "标签名", example = "限时购")
		public String labelName;

		@Schema(description = "标签价（分）", example = "9900")
		public Integer labelPrice;

		@Schema(description = "数量类型", example = "fixed")
		public String numType;

		@Schema(description = "数量（**字符串**，可 null）", example = "10")
		public String num;

		@Schema(description = "是否不限购", example = "2")
		public Integer isNotLimitNum;

		@Schema(description = "限购时间（**字符串**，可 null）", example = "0")
		public String limitTime;

		@Schema(description = "公司 ID（**字符串**，可 null）", example = "38")
		public String companyId;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;
	}

	/** medicine_data：恒存在，最多 2 键。 */
	@Schema(name = "PromotionsFrontMarketingItemMedicineData", description = "药品摘要（最多 2 键，均条件写入）")
	public static class PromotionsFrontMarketingItemMedicineDataDoc {

		@Schema(description = "限购数量（**条件键**：行内 max_num 非 null 才出现）", example = "0")
		public Integer max_num;

		@Schema(description = "是否处方药（**条件键**：medicine_is_prescription 或 is_prescription 非 null 才出现）", example = "0")
		public Integer is_prescription;
	}
}