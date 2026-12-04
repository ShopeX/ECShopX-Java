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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；供应商订单列表 items 元素（AdminOrderDetailPayloadMaps.itemToMap，**恒 65 键 + 5 个跨境条件键（type=1）**）。
 * 仅本供应商明细（supplier_id 过滤）；item_name 请求语言覆盖；item_spec_desc 重建（SQL 列名 typo 兜底，失败保留原值）。
 */
@Schema(name = "SupplierOrderListItem")
public class SupplierOrderListItemDoc {

	@Schema(description = "订单明细ID", example = "9001")
	public Long id;

	@Schema(description = "订单ID", example = "7001")
	public Long order_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户ID", example = "2001")
	public Long user_id;

	@Schema(description = "商品ID（goods）", example = "3001")
	public Long goods_id;

	@Schema(description = "货品ID（item）", example = "4001")
	public Long item_id;

	@Schema(description = "货品编号", example = "SKU-001")
	public String item_bn;

	@Schema(description = "商品编号", example = "G-001")
	public String goods_bn;

	@Schema(description = "成本金额（分）", example = "8000")
	public Integer cost_fee;

	@Schema(description = "佣金金额（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "店铺ID", example = "1")
	public Long shop_id;

	@Schema(description = "活动ID")
	public Long act_id;

	@Schema(description = "是否总仓库存", example = "true")
	public Boolean is_total_store;

	@Schema(description = "店铺ID（分销）", example = "0")
	public Long distributor_id;

	@Schema(description = "货品名称（请求语言译文非空时覆盖）", example = "示例商品 红色 L")
	public String item_name;

	@Schema(description = "单位", example = "件")
	public String item_unit;

	@Schema(description = "图片 URL", example = "https://cdn.example.com/item/4001.jpg")
	public String pic;

	@Schema(description = "数量", example = "2")
	public Integer num;

	@Schema(description = "单价（分）", example = "5000")
	public Integer price;

	@Schema(description = "成本单价（分）", example = "4000")
	public Integer cost_price;

	@Schema(description = "市场价（分）", example = "6000")
	public Integer market_price;

	@Schema(description = "小计金额（分）", example = "10000")
	public Integer total_fee;

	@Schema(description = "返利（分）", example = "0")
	public Integer rebate;

	@Schema(description = "返利合计（分）", example = "0")
	public Integer total_rebate;

	@Schema(description = "运费模板ID", example = "0")
	public Integer templates_id;

	@Schema(description = "货品金额（分）", example = "10000")
	public Integer item_fee;

	@Schema(description = "会员折扣（分）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券折扣（分）", example = "500")
	public Integer coupon_discount;

	@Schema(description = "折扣合计（分；为 0 时取会员+优惠券折扣之和）", example = "500")
	public Integer discount_fee;

	@Schema(description = "折扣明细数组（discount_info JSON 解析透传；为空时由 coupon/member_discount_desc 构造，元素附 type；无折扣 []）")
	public java.util.List<SupplierOrderListItemDiscountDoc> discount_info;

	@Schema(description = "附加服务信息（JSON 字符串原值）")
	public String add_service_info;

	@Schema(description = "明细类型（默认 normal）", example = "normal")
	public String order_item_type;

	@Schema(description = "优惠券折扣描述（JSON 字符串原值）", example = "{\"coupon_discount\":500,\"name\":\"满减券\"}")
	public String coupon_discount_desc;

	@Schema(description = "会员折扣描述（JSON 字符串原值）", example = "")
	public String member_discount_desc;

	@Schema(description = "是否已评价", example = "false")
	public Boolean is_rate;

	@Schema(description = "自动关闭售后时间（Unix 秒）")
	public Integer auto_close_aftersales_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer update_time;

	@Schema(description = "物流公司")
	public String delivery_corp;

	@Schema(description = "物流单号")
	public String delivery_code;

	@Schema(description = "发货凭证图")
	public String delivery_img;

	@Schema(description = "发货时间（Unix 秒）")
	public Integer delivery_time;

	@Schema(description = "发货状态（默认 PENDING）", example = "PENDING")
	public String delivery_status;

	@Schema(description = "售后状态")
	public String aftersales_status;

	@Schema(description = "已退款金额（分）", example = "0")
	public Integer refunded_fee;

	@Schema(description = "币种（默认 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（默认 1.0）", example = "1.0")
	public Float fee_rate;

	@Schema(description = "币种符号（默认 ￥）", example = "￥")
	public String fee_symbol;

	@Schema(description = "人民币金额（分；fee_rate×total_fee 四舍五入）", example = "10000")
	public Integer cny_fee;

	@Schema(description = "单品积分", example = "0")
	public Integer item_point;

	@Schema(description = "积分", example = "0")
	public Integer point;

	@Schema(description = "规格描述（**有规格时按 items_rel_attributes 重建为「属性名:值名,…」**（名称经请求语言覆盖）；重建失败保留原值）", example = "颜色:红色,尺码:L")
	public String item_spec_desc;

	@Schema(description = "体积", example = "0")
	public Integer volume;

	@Schema(description = "重量", example = "0.5")
	public Float weight;

	@Schema(description = "类型（1=跨境；触发 5 个跨境条件键）", example = "0")
	public Integer type;

	@Schema(description = "税率（**条件键：type=1**）")
	public String tax_rate;

	@Schema(description = "跨境税（分；条件键 type=1）")
	public Integer cross_border_tax;

	@Schema(description = "原产国名（条件键 type=1）")
	public String origincountry_name;

	@Schema(description = "原产国国旗图（条件键 type=1）")
	public String origincountry_img_url;

	@Schema(description = "应税金额（分；条件键 type=1）")
	public Integer taxable_fee;

	@Schema(description = "积分金额（分）", example = "0")
	public Integer point_fee;

	@Schema(description = "是否物流发货", example = "false")
	public Boolean is_logistics;

	@Schema(description = "分享积分", example = "0")
	public Integer share_points;

	@Schema(description = "上级分享积分", example = "0")
	public Integer up_share_points;

	@Schema(description = "已发货数量")
	public Integer delivery_item_num;

	@Schema(description = "已取消数量")
	public Integer cancel_item_num;

	@Schema(description = "获得积分", example = "0")
	public Integer get_points;

	@Schema(description = "供应商ID", example = "5")
	public Integer supplier_id;

	@Schema(description = "是否处方药（0/1）", example = "0")
	public Integer is_prescription;

	@Schema(description = "是否开票（0/1）", example = "0")
	public Integer is_invoice;
}
