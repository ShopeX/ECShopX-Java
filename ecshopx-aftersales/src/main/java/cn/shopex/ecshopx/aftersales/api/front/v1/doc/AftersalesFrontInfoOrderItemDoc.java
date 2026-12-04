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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；detail.orderItem（AdminOrderDetailPayloadMaps.itemToMap 70 键 − parity 移除 5 键〔add_service_info/coupon_discount_desc/member_discount_desc/type/up_share_points〕+ supplier_name = 66 键；9 ID 键字符串化；跨境 5 键条件〔type=1〕）。
 */
@Schema(name = "AftersalesFrontInfoOrderItem")
public class AftersalesFrontInfoOrderItemDoc {

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String order_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String company_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String user_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String goods_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String item_id;

	@Schema(description = "DB 原值（可 null）")
	public String item_bn;

	@Schema(description = "DB 原值（可 null）")
	public String goods_bn;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer cost_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer commission_fee;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String shop_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String act_id;

	@Schema(description = "DB 原值（缺省 true）")
	public Boolean is_total_store;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String distributor_id;

	@Schema(description = "DB 原值（可 null）")
	public String item_name;

	@Schema(description = "DB 原值（可 null）")
	public String item_unit;

	@Schema(description = "DB 原值（可 null）")
	public String pic;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer num;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer price;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer cost_price;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer market_price;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer total_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer rebate;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer total_rebate;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer templates_id;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer item_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer member_discount;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer coupon_discount;

	@Schema(description = "折扣合计（0 时回退 member_discount+coupon_discount）")
	public Integer discount_fee;

	@Schema(description = "折扣明细数组（discount_info JSON 解析；或 coupon/member 描述对象 + type 键；元素动态键，样例见 example）", example = "[{\"type\":\"coupon_discount\",\"name\":\"优惠券\",\"fee\":100}]")
	public java.util.List<Object> discount_info;

	@Schema(description = "DB 原值（缺省 \"normal\"）")
	public String order_item_type;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_rate;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer auto_close_aftersales_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer create_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer update_time;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_corp;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_code;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_img;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer delivery_time;

	@Schema(description = "DB 原值（缺省 \"PENDING\"）")
	public String delivery_status;

	@Schema(description = "DB 原值（可 null）")
	public String aftersales_status;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer refunded_fee;

	@Schema(description = "DB 原值（缺省 \"CNY\"）")
	public String fee_type;

	@Schema(description = "费率（整数值 → int）", nullable = true)
	public Object fee_rate;

	@Schema(description = "DB 原值（缺省 \"￥\"）")
	public String fee_symbol;

	@Schema(description = "人民币金额（fee_rate×total_fee 计算）", nullable = true)
	public Integer cny_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer item_point;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer point;

	@Schema(description = "DB 原值（可 null）")
	public String item_spec_desc;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer volume;

	@Schema(description = "重量（整数值 → int）", nullable = true)
	public Object weight;

	@Schema(description = "跨境税字段（**条件键：type=1 才写入**；本响应 type 键被 parity 移除但条件仍生效）", nullable = true)
	public Object tax_rate;

	@Schema(description = "跨境税字段（**条件键：type=1 才写入**；本响应 type 键被 parity 移除但条件仍生效）", nullable = true)
	public Object cross_border_tax;

	@Schema(description = "跨境税字段（**条件键：type=1 才写入**；本响应 type 键被 parity 移除但条件仍生效）", nullable = true)
	public Object origincountry_name;

	@Schema(description = "跨境税字段（**条件键：type=1 才写入**；本响应 type 键被 parity 移除但条件仍生效）", nullable = true)
	public Object origincountry_img_url;

	@Schema(description = "跨境税字段（**条件键：type=1 才写入**；本响应 type 键被 parity 移除但条件仍生效）", nullable = true)
	public Object taxable_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer point_fee;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_logistics;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer share_points;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer delivery_item_num;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer cancel_item_num;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer get_points;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer supplier_id;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer is_prescription;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer is_invoice;

	@Schema(description = "供应商名（attachDetail 写入：{operator_id,supplier_name} 对象；空 map → \"\"；无 supplier → \"\"）", example = "")
	public Object supplier_name;
}
