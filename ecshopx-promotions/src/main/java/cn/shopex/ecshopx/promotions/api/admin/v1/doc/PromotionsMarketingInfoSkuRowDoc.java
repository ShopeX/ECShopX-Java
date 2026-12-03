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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；满减满折详情 itemTreeLists / giftsItemLists 的 SKU 行
 * （EmployeePurchaseItemsSkuListService.loadSkuItemsListForMarketingGift：GoodsItemsListRowMapper.toRow 98 键
 * 去 MARKETING_GIFT_SKU_STRIP_KEYS 15 键 = 83 + 5 camel 镜像已含 → 88 基础键；
 * 经 DistributorItemsListSkuSpecApplier（nospec 归一/item_spec/item_spec_desc，空 item_spec 移除）、
 * applyTypeLabels（type_labels）、药品行 medicine_data 17 键 + medicine_spec（nospec）、medicine_data 兜底覆盖、
 * logistics_store、MultiSpecItemsTreeFormatter 树合并 spec_items）。
 * giftsItemLists 元素另加 gift_num/without_return（赠品关联值）。
 * spec_items 子行同构（@ArraySchema ref 本 schema，避免自引用类型）。
 */
@Schema(name = "PromotionsMarketingInfoSkuRow", description = "活动商品 SKU 行（88 基础键 + 条件规格/药品/树键）")
public class PromotionsMarketingInfoSkuRowDoc {

	@Schema(description = "SKU ID（多规格树主行为 default_item_id）", example = "1")
	public Long item_id;

	@Schema(description = "货品 SPU ID", example = "1")
	public Long goods_id;

	@Schema(description = "item_name（Items 域原值）", example = "")
	public String item_name;

	@Schema(description = "price（Items 域原值）", example = "1")
	public Long price;

	@Schema(description = "store（Items 域原值）", example = "1")
	public Long store;

	@Schema(description = "无规格（Boolean 归一）", example = "false")
	public Boolean nospec;

	@Schema(description = "item_category（Items 域原值）", example = "")
	public String item_category;

	@Schema(description = "主分类 ID（数字或原串）", example = "")
	public Object item_main_cat_id;

	@Schema(description = "商品类型（空白→services）", example = "")
	public String item_type;

	@Schema(description = "消费类型（缺省 every）", example = "")
	public String consume_type;

	@Schema(description = "图片数组（JSON 解码）", example = "")
	public java.util.List<Object> pics;

	@Schema(description = "other_product_materials（Items 域原值）", example = "")
	public java.util.List<Object> other_product_materials;

	@Schema(description = "类型标签数组（items_rel_type，标量字符串化）", example = "")
	public java.util.List<PromotionsMarketingInfoSkuTypeLabelDoc> type_labels;

	@Schema(description = "brand_logo（Items 域原值）", example = "")
	public String brand_logo;

	@Schema(description = "goods_brand（Items 域原值）", example = "")
	public String goods_brand;

	@Schema(description = "supplier_id（Items 域原值）", example = "1")
	public Long supplier_id;

	@Schema(description = "distributor_id（Items 域原值）", example = "1")
	public Long distributor_id;

	@Schema(description = "brand_id（Items 域原值）", example = "1")
	public Long brand_id;

	@Schema(description = "approve_status（Items 域原值）", example = "")
	public String approve_status;

	@Schema(description = "审核状态（空白→null）", example = "")
	public String audit_status;

	@Schema(description = "audit_reason（Items 域原值）", example = "")
	public String audit_reason;

	@Schema(description = "item_bn（Items 域原值）", example = "")
	public String item_bn;

	@Schema(description = "barcode（Items 域原值）", example = "")
	public String barcode;

	@Schema(description = "brief（Items 域原值）", example = "")
	public String brief;

	@Schema(description = "is_default（Items 域原值）", example = "false")
	public Boolean is_default;

	@Schema(description = "默认 SKU ID（≤0 时回填 item_id）", example = "1")
	public Long default_item_id;

	@Schema(description = "supplier_item_id（Items 域原值）", example = "1")
	public Long supplier_item_id;

	@Schema(description = "market_price（Items 域原值）", example = "1")
	public Long market_price;

	@Schema(description = "cost_price（Items 域原值）", example = "1")
	public Long cost_price;

	@Schema(description = "goods_bn（Items 域原值）", example = "")
	public String goods_bn;

	@Schema(description = "templates_id（Items 域原值）", example = "1")
	public Long templates_id;

	@Schema(description = "sort（Items 域原值）", example = "1")
	public Long sort;

	@Schema(description = "重量（十进制字符串）", example = "")
	public String weight;

	@Schema(description = "volume（Items 域原值）", example = "0")
	public Double volume;

	@Schema(description = "返利（字符串，null→空串）", example = "")
	public String rebate;

	@Schema(description = "返利配置（JSON 解析，非法 null）", example = "")
	public Object rebate_conf;

	@Schema(description = "返利类型（缺省 default）", example = "")
	public String rebate_type;

	@Schema(description = "is_gift（Items 域原值）", example = "false")
	public Boolean is_gift;

	@Schema(description = "is_market（Items 域原值）", example = "1")
	public Long is_market;

	@Schema(description = "pics_create_qrcode（Items 域原值）", example = "")
	public java.util.List<Object> pics_create_qrcode;

	@Schema(description = "视频类型（缺省 local）", example = "")
	public String video_type;

	@Schema(description = "videos（Items 域原值）", example = "")
	public String videos;

	@Schema(description = "video_pic_url（Items 域原值）", example = "")
	public String video_pic_url;

	@Schema(description = "enable_agreement（Items 域原值）", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "is_show_specimg（Items 域原值）", example = "false")
	public Boolean is_show_specimg;

	@Schema(description = "date_type（Items 域原值）", example = "")
	public String date_type;

	@Schema(description = "begin_date（Items 域原值）", example = "1")
	public Integer begin_date;

	@Schema(description = "end_date（Items 域原值）", example = "1")
	public Integer end_date;

	@Schema(description = "fixed_term（Items 域原值）", example = "1")
	public Integer fixed_term;

	@Schema(description = "is_point（Items 域原值）", example = "false")
	public Boolean is_point;

	@Schema(description = "point（Items 域原值）", example = "1")
	public Integer point;

	@Schema(description = "商品来源（缺省 mall）", example = "")
	public String item_source;

	@Schema(description = "tax_rate（Items 域原值）", example = "1")
	public Long tax_rate;

	@Schema(description = "crossborder_tax_rate（Items 域原值）", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "origincountry_id（Items 域原值）", example = "1")
	public Long origincountry_id;

	@Schema(description = "taxstrategy_id（Items 域原值）", example = "1")
	public Long taxstrategy_id;

	@Schema(description = "taxation_num（Items 域原值）", example = "1")
	public Long taxation_num;

	@Schema(description = "regions_id（Items 域原值）", example = "")
	public String regions_id;

	@Schema(description = "regions（Items 域原值）", example = "")
	public String regions;

	@Schema(description = "特殊类型（缺省 normal）", example = "")
	public String special_type;

	@Schema(description = "item_address_province（Items 域原值）", example = "")
	public String item_address_province;

	@Schema(description = "item_address_city（Items 域原值）", example = "")
	public String item_address_city;

	@Schema(description = "profit_type（Items 域原值）", example = "1")
	public Long profit_type;

	@Schema(description = "profit_fee（Items 域原值）", example = "1")
	public Long profit_fee;

	@Schema(description = "is_profit（Items 域原值）", example = "false")
	public Boolean is_profit;

	@Schema(description = "is_package（Items 域原值）", example = "false")
	public Boolean is_package;

	@Schema(description = "type（Items 域原值）", example = "1")
	public Long type;

	@Schema(description = "start_num（Items 域原值）", example = "1")
	public Long start_num;

	@Schema(description = "delivery_time（Items 域原值）", example = "1")
	public Long delivery_time;

	@Schema(description = "item_unit（Items 域原值）", example = "")
	public String item_unit;

	@Schema(description = "goods_function（Items 域原值）", example = "")
	public String goods_function;

	@Schema(description = "goods_series（Items 域原值）", example = "")
	public String goods_series;

	@Schema(description = "goods_color（Items 域原值）", example = "")
	public String goods_color;

	@Schema(description = "sales（Items 域原值）", example = "1")
	public Integer sales;

	@Schema(description = "created（Items 域原值）", example = "1")
	public Long created;

	@Schema(description = "updated（Items 域原值）", example = "1")
	public Integer updated;

	@Schema(description = "is_medicine（Items 域原值）", example = "1")
	public Long is_medicine;

	@Schema(description = "is_prescription（Items 域原值）", example = "1")
	public Long is_prescription;

	@Schema(description = "tdk_content（Items 域原值）", example = "")
	public String tdk_content;

	@Schema(description = "is_epidemic（Items 域原值）", example = "1")
	public Long is_epidemic;

	@Schema(description = "company_id（Items 域原值）", example = "1")
	public Long company_id;

	@Schema(description = "audit_date（Items 域原值）", example = "1")
	public Integer audit_date;

	@Schema(description = "is_taobao（Items 域原值）", example = "1")
	public Long is_taobao;

	@Schema(description = "item_id 驼峰镜像", example = "1")
	public Long itemId;

	@Schema(description = "consume_type 镜像", example = "")
	public String consumeType;

	@Schema(description = "item_name 镜像", example = "")
	public String itemName;

	@Schema(description = "item_bn 镜像", example = "")
	public String itemBn;

	@Schema(description = "company_id 镜像", example = "1")
	public Long companyId;

	@Schema(description = "【条件：有规格关联】规格数组（8 键；空数组被移除）")
	public java.util.List<PromotionsMarketingInfoSkuSpecDoc> item_spec;

	@Schema(description = "规格描述（spec_name:spec_value_name 逗号拼接；无规格空串）")
	public String item_spec_desc;

	@Schema(description = "药品摘要（is_medicine=1 且有药品行 → 17 键；否则兜底 {max_num?,is_prescription?}）")
	public PromotionsMarketingInfoSkuMedicineDoc medicine_data;

	@Schema(description = "【条件：药品且 nospec】药品规格")
	public String medicine_spec;

	@Schema(description = "物流仓库存（缺省 0）")
	public Integer logistics_store;

	@Schema(description = "【仅 giftsItemLists】赠送数量（赠品关联值，null→0）")
	public Integer gift_num;

	@Schema(description = "【仅 giftsItemLists】退货不退赠品（null→false）")
	public Boolean without_return;


	@ArraySchema(
			schema = @Schema(ref = "#/components/schemas/PromotionsMarketingInfoSkuRow"),
			arraySchema = @Schema(description = "【仅 itemTreeLists 多规格主行】子 SKU 行数组（同构，不含 spec_items）"))
	public java.util.List<Object> spec_items;
}
