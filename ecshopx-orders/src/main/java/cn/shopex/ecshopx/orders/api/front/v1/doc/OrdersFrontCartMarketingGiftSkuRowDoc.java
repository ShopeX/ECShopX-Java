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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontBrowseHistoryItemRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；赠品/换购 SKU 行（allOf 复用 MembersFrontBrowseHistoryItemRow=toRow 全量 103 键 + 本类差量）。
 * 证据：EmployeePurchaseItemsSkuListService.loadSkuItemsListForMarketingGift（applyListThumbPics=false 路径）——
 * stripMarketingGiftSkuExtras 移除 15 富化键（promotion_activity/activity_price/tagList/operator_name/distributor_name/
 * item_holder/supplier_name/gross_profit_rate/commission_ratio/itemMainCatName/itemCatName/data_source/item_cat_id/
 * intro/purchase_agreement）→ pics JSON 解码 → DistributorItemsListSkuSpecApplier（nospec Boolean 归一、
 * item_type 空 → services、default_item_id≤0 回填 item_id、item_spec 8 键数组【空数组移除】、item_spec_desc 拼接）、
 * applyTypeLabels（type_labels 11 键 camel）、药品行 medicine_data 17 键 + medicine_spec（nospec）+ 兜底
 * {max_num?,is_prescription?} 覆写、enrichListRowsWithLogisticsStore（logistics_store 缺省 0）、camel 镜像兜底。
 * orders 无 promotions Maven 依赖（promotions 经 common 端口反向调 goods），无法引用 PromotionsMarketingInfoSkuRowDoc，
 * 本包以 allOf 复用同型 toRow 行 + 差量键（键集一致）。**本路径无多规格树合并，无 spec_items**。
 */
@Schema(name = "OrdersFrontCartMarketingGiftSkuRow", allOf = {MembersFrontBrowseHistoryItemRowDoc.class},
		description = "赠品/换购 SKU 行（toRow 103 键 − 15 富化占位键 + 规格/药品/物流键；占位键实际不出现，见类注释）")
public class OrdersFrontCartMarketingGiftSkuRowDoc {

	@Schema(description = "规格数组（**条件**：有规格关联；恒 8 键；空数组被移除）")
	public List<OrdersFrontCartSkuSpecDoc> item_spec;

	@Schema(description = "规格描述（spec_name:spec_value_name 逗号拼接；无规格 \"\"）", example = "颜色:红")
	public String item_spec_desc;

	@Schema(description = "类型标签（覆写基类占位 []：items_rel_type 11 键 camel，created 倒序；结构同 GoodsItemsTypeLabel）")
	public List<OrdersFrontCartSkuTypeLabelDoc> type_labels;

	@Schema(description = "药品信息（**条件**：is_medicine=1；有药品行 17 键，否则兜底 {max_num?,is_prescription?}）",
			example = "{\"max_num\":2,\"is_prescription\":0}")
	public Object medicine_data;

	@Schema(description = "药品规格（**条件**：药品且 nospec=true；null → \"\"）", example = "10mg")
	public String medicine_spec;

	@Schema(description = "物流仓库存（缺省 0）", example = "0")
	public Integer logistics_store;

	@Schema(name = "OrdersFrontCartSkuSpec", description = "SKU 规格元素（ItemsRelAttrValuesQueryService，恒 8 键）")
	public static class OrdersFrontCartSkuSpecDoc {

		@Schema(description = "SKU ID", example = "1002")
		public Long item_id;

		@Schema(description = "规格属性 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "1")
		public Long spec_value_id;

		@Schema(description = "规格名（缺省 \"\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义值名（可 null）", example = "null")
		public String spec_custom_value_name;

		@Schema(description = "规格值名（自定义优先）", example = "红")
		public String spec_value_name;

		@Schema(description = "商品图 URL 数组（无 []）")
		public List<String> item_image_url;

		@Schema(description = "规格图（商品图首张优先，否则属性值图；无 \"\"）", example = "")
		public String spec_image_url;
	}

	@Schema(name = "OrdersFrontCartSkuTypeLabel", description = "类型标签（ItemsSkuListAssembler.relTypeToLabelMap，恒 11 键 camel，数值字符串化）")
	public static class OrdersFrontCartSkuTypeLabelDoc {

		@Schema(description = "SKU ID（字符串，可 null）", example = "1002")
		public String itemId;

		@Schema(description = "标签 ID（字符串，可 null）", example = "1")
		public String labelId;

		@Schema(description = "标签名", example = "热销")
		public String labelName;

		@Schema(description = "标签价（分 Int，可 null）", example = "0")
		public Integer labelPrice;

		@Schema(description = "数量类型（可 null）", example = "null")
		public String numType;

		@Schema(description = "数量（字符串，可 null）", example = "1")
		public String num;

		@Schema(description = "是否不限数量（缺省 2）", example = "2")
		public Integer isNotLimitNum;

		@Schema(description = "限时（字符串，可 null）", example = "0")
		public String limitTime;

		@Schema(description = "公司 ID（字符串，可 null）", example = "38")
		public String companyId;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764892800")
		public Integer updated;
	}
}