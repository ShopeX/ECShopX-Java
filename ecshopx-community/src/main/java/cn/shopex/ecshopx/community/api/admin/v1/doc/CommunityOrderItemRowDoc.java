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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；订单商品行（AdminOrderDetailPayloadMaps.itemToMap 70 键 + 详情装饰 9 键 = 79 键，
 * 其中 tax_rate 等 5 键仅 type=1 跨境、item_spec/sale_price/delivery_corp_name 条件出现）。
 */
@Schema(name = "CommunityOrderItemRow", description = "订单商品行（70 基础 + 9 装饰/条件 = 79 键上限）")
public class CommunityOrderItemRowDoc {

	@Schema(description = "id", nullable = true, example = "1")
	public Long id;

	@Schema(description = "order_id", nullable = true, example = "1001")
	public Long order_id;

	@Schema(description = "company_id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "user_id", nullable = true)
	public Long user_id;

	@Schema(description = "goods_id", nullable = true, example = "2001")
	public Long goods_id;

	@Schema(description = "item_id", nullable = true, example = "1001")
	public Long item_id;

	@Schema(description = "item_bn", nullable = true, example = "BN1001")
	public String item_bn;

	@Schema(description = "goods_bn", nullable = true)
	public String goods_bn;

	@Schema(description = "cost_fee", nullable = true)
	public Integer cost_fee;

	@Schema(description = "commission_fee", nullable = true)
	public Integer commission_fee;

	@Schema(description = "shop_id", nullable = true)
	public Long shop_id;

	@Schema(description = "act_id", nullable = true)
	public Long act_id;

	@Schema(description = "is_total_store", nullable = true)
	public Boolean is_total_store;

	@Schema(description = "distributor_id", nullable = true)
	public Long distributor_id;

	@Schema(description = "item_name", nullable = true, example = "示例商品")
	public String item_name;

	@Schema(description = "item_unit", nullable = true)
	public String item_unit;

	@Schema(description = "pic", nullable = true)
	public String pic;

	@Schema(description = "num", nullable = true, example = "2")
	public Integer num;

	@Schema(description = "price", nullable = true, example = "100")
	public Integer price;

	@Schema(description = "cost_price", nullable = true)
	public Integer cost_price;

	@Schema(description = "market_price", nullable = true)
	public Integer market_price;

	@Schema(description = "total_fee", nullable = true, example = "200")
	public Integer total_fee;

	@Schema(description = "rebate", nullable = true)
	public Integer rebate;

	@Schema(description = "total_rebate", nullable = true)
	public Integer total_rebate;

	@Schema(description = "templates_id", nullable = true)
	public Integer templates_id;

	@Schema(description = "item_fee", nullable = true)
	public Integer item_fee;

	@Schema(description = "member_discount", nullable = true)
	public Integer member_discount;

	@Schema(description = "coupon_discount", nullable = true)
	public Integer coupon_discount;

	@Schema(description = "优惠金额（分；0 时取 member_discount+coupon_discount）", nullable = true)
	public Integer discount_fee;

	@Schema(description = "优惠明细（discount_info JSON 或券/会员优惠 desc 解析，元素带 type 键；无 []）", nullable = true)
	public List<Object> discount_info;

	@Schema(description = "add_service_info", nullable = true)
	public String add_service_info;

	@Schema(description = "order_item_type", nullable = true)
	public String order_item_type;

	@Schema(description = "coupon_discount_desc", nullable = true)
	public String coupon_discount_desc;

	@Schema(description = "member_discount_desc", nullable = true)
	public String member_discount_desc;

	@Schema(description = "is_rate", nullable = true)
	public Boolean is_rate;

	@Schema(description = "auto_close_aftersales_time", nullable = true)
	public Integer auto_close_aftersales_time;

	@Schema(description = "create_time", nullable = true)
	public Integer create_time;

	@Schema(description = "update_time", nullable = true)
	public Integer update_time;

	@Schema(description = "delivery_corp", nullable = true)
	public String delivery_corp;

	@Schema(description = "delivery_code", nullable = true)
	public String delivery_code;

	@Schema(description = "delivery_img", nullable = true)
	public String delivery_img;

	@Schema(description = "delivery_time", nullable = true)
	public Integer delivery_time;

	@Schema(description = "delivery_status", nullable = true, example = "DONE")
	public String delivery_status;

	@Schema(description = "aftersales_status", nullable = true)
	public String aftersales_status;

	@Schema(description = "refunded_fee", nullable = true)
	public Integer refunded_fee;

	@Schema(description = "fee_type", nullable = true)
	public String fee_type;

	@Schema(description = "fee_rate", nullable = true)
	public String fee_rate;

	@Schema(description = "fee_symbol", nullable = true)
	public String fee_symbol;

	@Schema(description = "人民币汇率换算金额（分，计算值）", nullable = true)
	public Integer cny_fee;

	@Schema(description = "item_point", nullable = true)
	public Integer item_point;

	@Schema(description = "point", nullable = true)
	public Integer point;

	@Schema(description = "规格描述（SKU 端口按 spec_name:spec_value_name 逗号拼接覆盖）", nullable = true)
	public String item_spec_desc;

	@Schema(description = "volume", nullable = true)
	public Integer volume;

	@Schema(description = "weight", nullable = true)
	public String weight;

	@Schema(description = "type", nullable = true)
	public Integer type;

	@Schema(description = "税率（**条件键：type=1 跨境才出现**）", nullable = true)
	public Integer tax_rate;

	@Schema(description = "跨境税（条件键 type=1）", nullable = true)
	public Integer cross_border_tax;

	@Schema(description = "产地国名（条件键 type=1）", nullable = true)
	public String origincountry_name;

	@Schema(description = "产地国旗图（条件键 type=1）", nullable = true)
	public String origincountry_img_url;

	@Schema(description = "计税金额（条件键 type=1）", nullable = true)
	public Integer taxable_fee;

	@Schema(description = "point_fee", nullable = true)
	public Integer point_fee;

	@Schema(description = "is_logistics", nullable = true)
	public Boolean is_logistics;

	@Schema(description = "share_points", nullable = true)
	public Integer share_points;

	@Schema(description = "up_share_points", nullable = true)
	public Integer up_share_points;

	@Schema(description = "已发货数量（DONE 且未记录时补 num；钳制 ≤num）", nullable = true)
	public Integer delivery_item_num;

	@Schema(description = "cancel_item_num", nullable = true)
	public Integer cancel_item_num;

	@Schema(description = "get_points", nullable = true)
	public Integer get_points;

	@Schema(description = "supplier_id", nullable = true)
	public Integer supplier_id;

	@Schema(description = "is_prescription", nullable = true)
	public Integer is_prescription;

	@Schema(description = "is_invoice", nullable = true)
	public Integer is_invoice;

	@Schema(description = "商品归属（catalog 端口覆盖：self / supplier / distributor）", nullable = true, example = "self")
	public String item_holder;

	@Schema(description = "供应商名（item_holder=supplier 时查名，否则空串）", nullable = true, example = "")
	public String supplier_name;

	@Schema(description = "售后中金额（本接口恒 0）", nullable = true)
	public Integer after_sales_fee;

	@Schema(description = "剩余可退金额（=total_fee）", nullable = true)
	public Integer remain_fee;

	@Schema(description = "剩余可退积分（=point_fee）", nullable = true)
	public Integer remain_point;

	@Schema(description = "可退金额（=total_fee−refunded_fee）", nullable = true)
	public Integer refundable_amount;

	@Schema(description = "物流公司名（delivery_corp 非空时=code）", nullable = true)
	public String delivery_corp_name;

	@Schema(description = "真实 SKU 规格（条件键：item_spec 属性存在时出现；元素 8 键 item_id/spec_id/spec_value_id/spec_name/spec_custom_value_name/spec_value_name/item_image_url/spec_image_url）", nullable = true)
	public List<Object> item_spec;

	@Schema(description = "目录售价（条件键：目录命中时字符串分值）", nullable = true)
	public String sale_price;

}
