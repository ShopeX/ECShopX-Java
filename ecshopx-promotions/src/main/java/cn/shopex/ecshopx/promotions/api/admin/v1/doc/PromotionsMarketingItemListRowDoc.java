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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动商品列表行（EmployeePurchaseItemsSkuListService.itemsRowToMap:303-381 非 null 条件键
 * + brand_logo/distributor_id/logistics_store 恒在；applyPostQuerySkuEnrichment(false)：pics JSON 解码、
 * nospec Boolean 归一、item_spec/item_spec_desc、item_type 空白→services、type_labels、药品行 17 键+medicine_spec、
 * medicine_data 兜底；再 mergeActivityFieldsOntoSkuRow:163-181 覆盖活动字段）。
 * item_id DESC；SKU 查询上限 2000。marketing_id/company_id 为字符串（活动 payload 值）；活动查无时这些值为 null。
 */
@Schema(name = "PromotionsMarketingItemListRow")
public class PromotionsMarketingItemListRowDoc {

	@Schema(description = "【非 null 才出】SKU ID", example = "101")
	public Long item_id;

	@Schema(description = "公司 ID（**merge 覆盖为活动 payload 字符串**；活动查无 null）", example = "1")
	public String company_id;

	@Schema(description = "【非 null 才出】商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "【非 null 才出】上架状态（onsale 等）", example = "onsale")
	public String approve_status;

	@Schema(description = "库存（null→0）", example = "10")
	public Integer store;

	@Schema(description = "【非 null 才出】售价（分）", example = "1234")
	public Integer price;

	@Schema(description = "图片（JSON 解码数组；null/空/非法 → null）", example = "null")
	public Object pics;

	@Schema(description = "【非 null 才出】市场价（分）", example = "1500")
	public Integer market_price;

	@Schema(description = "【非 null 才出】简介", example = "")
	public String brief;

	@Schema(description = "商品类型（空白→services）", example = "normal")
	public String item_type;

	@Schema(description = "无规格（Boolean 归一）", example = "true")
	public Boolean nospec;

	@Schema(description = "【非 null 才出】货品 SPU ID", example = "100")
	public Long goods_id;

	@Schema(description = "【非 null 才出】分类", example = "1")
	public String item_category;

	@Schema(description = "【非 null 才出】商品类型码", example = "0")
	public Integer type;

	@Schema(description = "【非 null 才出】跨境税率", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "【非 null 才出】税策略 ID", example = "0")
	public Long taxstrategy_id;

	@Schema(description = "【非 null 才出】税号", example = "0")
	public Integer taxation_num;

	@Schema(description = "【非 null 才出】原产国 ID", example = "0")
	public Long origincountry_id;

	@Schema(description = "【非 null 才出】是否药品", example = "0")
	public Integer is_medicine;

	@Schema(description = "【非 null 才出】是否处方药", example = "0")
	public Integer is_prescription;

	@Schema(description = "【非 null 才出】特殊类型", example = "normal")
	public String special_type;

	@Schema(description = "品牌 logo（null→空串，恒在）", example = "")
	public String brand_logo;

	@Schema(description = "店铺 ID（null→0，恒在）", example = "0")
	public Integer distributor_id;

	@Schema(description = "【非 null 才出】是否赠品", example = "false")
	public Boolean is_gift;

	@Schema(description = "【非 null 才出】起购数", example = "0")
	public Integer start_num;

	@Schema(description = "默认 SKU ID（非 null 才出；spec applier ≤0 回填 item_id）", example = "101")
	public Long default_item_id;

	@Schema(description = "物流仓库存（恒 0，本路径不 enrich）", example = "0")
	public Integer logistics_store;

	@Schema(description = "规格数组（8 键；无规格空数组保留）", example = "")
	public java.util.List<PromotionsMarketingInfoSkuSpecDoc> item_spec;

	@Schema(description = "规格描述（null→空串）", example = "")
	public String item_spec_desc;

	@Schema(description = "类型标签数组（11 键）", example = "")
	public java.util.List<PromotionsMarketingInfoSkuTypeLabelDoc> type_labels;

	@Schema(description = "药品摘要（药品行 17 键；否则兜底 {max_num?,is_prescription?}）", example = "")
	public PromotionsMarketingInfoSkuMedicineDoc medicine_data;

	@Schema(description = "【条件：药品且 nospec】药品规格", example = "")
	public String medicine_spec;

	@Schema(description = "【条件：药品行平铺】药品类型（17 键平铺，见 PromotionsMarketingInfoSkuMedicine 同名键）", example = "1")
	public Integer medicine_type;

	@Schema(description = "活动 ID（merge 覆盖，字符串；活动查无 null）", example = "1")
	public String marketing_id;

	@Schema(description = "活动类型（merge 覆盖；活动查无 null）", example = "full_minus")
	public String marketing_type;

	@Schema(description = "促销标签（merge 覆盖；可 null）", example = "null")
	public String promotion_tag;

	@Schema(description = "活动开始时间（merge 覆盖，Unix 秒；活动查无 null）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "活动结束时间（merge 覆盖；活动查无 null）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "恒 true（merge 写入）", example = "true")
	public Boolean is_show;

	@Schema(description = "= item_name（null→空串，merge 写入）", example = "示例商品")
	public String item_brief;

	@Schema(description = "恒 true（merge 写入，**Boolean 非字符串**）", example = "true")
	public Boolean status;

}
