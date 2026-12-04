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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动详情 items 元素（同列表 merge 行 95 键 + spec_items 条件键 + buy_num 恒写入 + min_delivery_num〔num 模式〕/total_fee〔money 模式〕条件键）。
 */
@Schema(name = "CommunityActivityDetailItem")
public class CommunityActivityDetailItemDoc {

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object activity_id;

	@Schema(description = "活动 goods_id（左表覆盖）", nullable = true)
	public Object goods_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_id;

	@Schema(description = "活动商品名（左表覆盖）", nullable = true)
	public Object item_name;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_spec_desc;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_brief;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_pics;

	@Schema(description = "活动价（分；左表覆盖 items.price）", nullable = true)
	public Object price;

	@Schema(description = "活动成本价（左表覆盖）", nullable = true)
	public Object cost_price;

	@Schema(description = "活动市场价（左表覆盖）", nullable = true)
	public Object market_price;

	@Schema(description = "活动库存（左表覆盖）", nullable = true)
	public Object store;

	@Schema(description = "活动商品行创建时间（左表）", nullable = true)
	public Object created_at;

	@Schema(description = "活动商品行更新时间（左表）", nullable = true)
	public Object updated_at;

	@Schema(description = "空白 → services", nullable = true)
	public Object item_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object consume_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_show_specimg;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object barcode;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object sales;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object approve_status;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object rebate;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object rebate_conf;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_point;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object point;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_source;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object brand_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_market;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_unit;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_bn;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object brief;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object special_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object goods_function;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object goods_series;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object volume;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object supplier_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object supplier_item_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object goods_color;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object goods_brand;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_address_province;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_address_city;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object regions_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object regions;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object brand_logo;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object sort;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object templates_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_default;

	@Schema(description = "布尔化（true/1 → true）", nullable = true)
	public Object nospec;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object default_item_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object pics;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object pics_create_qrcode;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object distributor_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object company_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object enable_agreement;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object date_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object item_category;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object rebate_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object weight;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object begin_date;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object end_date;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object fixed_term;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object tax_rate;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object created;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object updated;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object video_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object videos;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object video_pic_url;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object audit_status;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object audit_reason;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_gift;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_package;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object profit_type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object profit_fee;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_profit;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object crossborder_tax_rate;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object origincountry_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object taxstrategy_id;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object taxation_num;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object type;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object tdk_content;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_epidemic;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object goods_bn;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object audit_date;

	@Schema(description = "null → 0", nullable = true)
	public Object is_medicine;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_prescription;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object start_num;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object delivery_time;

	@Schema(description = "DB 原值（items 表列或活动商品行左表键；可 null）", nullable = true)
	public Object is_taobao;

	@Schema(description = "= item_id 别名（驼峰）", nullable = true)
	public Object itemId;

	@Schema(description = "= consume_type（null → 空串）", nullable = true)
	public Object consumeType;

	@Schema(description = "= item_name（null → 空串）", nullable = true)
	public Object itemName;

	@Schema(description = "= item_bn（null → 空串）", nullable = true)
	public Object itemBn;

	@Schema(description = "= company_id 别名", nullable = true)
	public Object companyId;

	@Schema(description = "= item_category 别名", nullable = true)
	public Object item_main_cat_id;

	@Schema(description = "恒 null", nullable = true)
	public Object item_cat_id;

	@Schema(description = "恒 []", nullable = true)
	public Object type_labels;

	@Schema(description = "规格行数组（**条件键：同 goods 多规格时**；元素为同构 merge 行，含自身嵌套截断——见描述；用 ref 避免自引用）")
	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/CommunityActivityListItem"), arraySchema = @Schema(description = "多规格聚合：default 行 + spec 行"))
	public java.util.List<Object> spec_items;

	@Schema(description = "已购数量（恒写入；num 模式=sum 明细购买数；money 模式=goods 聚合 buy_num）", example = "0")
	public Long buy_num;

	@Schema(description = "起送量（**条件键：condition_type=num（缺省）**；community_items.min_delivery_num，无 → 0）", example = "0")
	public Integer min_delivery_num;

	@Schema(description = "已购金额（**条件键：condition_type=money**；goods 聚合 BigDecimal，无 → 0）", example = "0")
	public Object total_fee;
}
