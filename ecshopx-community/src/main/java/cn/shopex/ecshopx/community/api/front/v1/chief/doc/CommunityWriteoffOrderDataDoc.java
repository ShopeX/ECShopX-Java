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
 * 仅 OpenAPI 文档；自助核销成功 data（核销事务后重查订单行 → NormalOrdersServiceOrderDataAssembler.toServiceOrderData **125 键原样，无 PHP parity 规范化**——与售后详情 order_info 122 键不同）。
 * 核销后 ziti_status/order_status/delivery_status=DONE、delivery_time/end_time/update_time=now、left_aftersales_num=行数量和、order_auto_close_aftersales_time=now+latest_aftersale_time 天。
 */
@Schema(name = "CommunityWriteoffOrderData")
public class CommunityWriteoffOrderDataDoc {

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long order_id;

	@Schema(description = "DB 原值（可 null）")
	public String title;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long company_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long user_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long act_id;

	@Schema(description = "DB 原值（可 null）")
	public String mobile;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer commission_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer freight_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer freight_point;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer freight_point_fee;

	@Schema(description = "DB 原值（缺省 \"cash\"）")
	public String freight_type;

	@Schema(description = "DB 原值（可 null）")
	public String item_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer item_point;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer cost_fee;

	@Schema(description = "DB 原值（可 null）")
	public String total_fee;

	@Schema(description = "DB 原值（可 null）")
	public String market_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer step_paid_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer total_rebate;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long distributor_id;

	@Schema(description = "DB 原值（缺省 \"self\"）")
	public String order_holder;

	@Schema(description = "DB 原值（缺省 \"logistics\"）")
	public String receipt_type;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long ziti_code;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long shop_id;

	@Schema(description = "核销后恒 DONE")
	public String ziti_status;

	@Schema(description = "核销后恒 DONE")
	public String order_status;

	@Schema(description = "DB 原值（缺省 \"member\"）")
	public String order_source;

	@Schema(description = "DB 原值（缺省 \"normal\"）")
	public String order_type;

	@Schema(description = "DB 原值（缺省 \"normal\"）")
	public String order_class;

	@Schema(description = "DB 原值（可 null）")
	public String auto_cancel_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object auto_cancel_seconds;

	@Schema(description = "DB 原值（可 null）")
	public String auto_finish_time;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_distribution;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long source_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long monitor_id;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long salesman_id;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_corp;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_corp_source;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_code;

	@Schema(description = "DB 原值（可 null）")
	public String delivery_img;

	@Schema(description = "核销后恒 DONE")
	public String delivery_status;

	@Schema(description = "DB 原值（缺省 \"NO_APPLY_CANCEL\"）")
	public String cancel_status;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer delivery_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long end_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object end_date;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_name;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_mobile;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_zip;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_state;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_city;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_district;

	@Schema(description = "DB 原值（可 null）")
	public String receiver_address;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer member_discount;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer coupon_discount;

	@Schema(description = "折扣合计（0 时回退 member+coupon）")
	public Integer discount_fee;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer create_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer update_time;

	@Schema(description = "DB 原值（缺省 \"CNY\"）")
	public String fee_type;

	@Schema(description = "DB 原值（缺省 1.0f）", nullable = true)
	public Object fee_rate;

	@Schema(description = "DB 原值（缺省 \"￥\"）")
	public String fee_symbol;

	@Schema(description = "人民币金额（fee_rate×total_fee）", nullable = true)
	public Integer cny_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer point;

	@Schema(description = "DB 原值（缺省 \"\"）")
	public String pay_type;

	@Schema(description = "DB 原值（可 null）")
	public String pay_channel;

	@Schema(description = "DB 原值（可 null）")
	public String remark;

	@Schema(description = "DB 原值（缺省 \"\"）")
	public String distributor_remark;

	@Schema(description = "DB 原值（可 null）")
	public String third_params;

	@Schema(description = "DB 原值（可 null）")
	public String invoice;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer send_point;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_rate;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_invoiced;

	@Schema(description = "DB 原值（可 null）")
	public String invoice_number;

	@Schema(description = "DB 原值（缺省 \"processing\"）")
	public String audit_status;

	@Schema(description = "DB 原值（缺省 \"正在审核订单\"）")
	public String audit_msg;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer point_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer point_use;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer uppoint_use;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer point_up_use;

	@Schema(description = "DB 原值（缺省 \"NOTPAY\"）")
	public String pay_status;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer get_points;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer bonus_points;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer get_point_type;

	@Schema(description = "DB 原值（可 null）")
	public String pack;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_shopscreen;

	@Schema(description = "DB 原值（缺省 false）")
	public Boolean is_logistics;

	@Schema(description = "DB 原值（缺省 1）")
	public Integer is_profitsharing;

	@Schema(description = "DB 原值（缺省 1）")
	public Integer profitsharing_status;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer order_auto_close_aftersales_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer profitsharing_rate;

	@Schema(description = "DB 原值（可 null）")
	public String bind_auth_code;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer extra_points;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long sale_salesman_distributor_id;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long bind_salesman_id;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long bind_salesman_distributor_id;

	@Schema(description = "DB 原值（可 null）")
	public String chat_id;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer is_consumption;

	@Schema(description = "DB 原值（缺省 \"07\"）")
	public String app_pay_type;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object app_pay_type_desc;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long merchant_id;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long subdistrict_parent_id;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long subdistrict_id;

	@Schema(description = "DB 原值（缺省 \"\"）")
	public String building_number;

	@Schema(description = "DB 原值（缺省 \"\"）")
	public String house_number;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer operator_id;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer left_aftersales_num;

	@Schema(description = "DB 原值（可 null）")
	public String source_from;

	@Schema(description = "DB 原值（缺省 \"NOTMERCHANT\"）")
	public String self_delivery_status;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long self_delivery_operator_id;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer self_delivery_fee;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer self_delivery_time;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer supplier_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long self_delivery_end_time;

	@Schema(description = "DB 原值（缺省 -1）")
	public Integer offline_payment_status;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer prescription_status;

	@Schema(description = "DB 原值（缺省 \"PENDING\"）")
	public String invoice_status;

	@Schema(description = "DB 原值（可 null）")
	public String dm_point_preid;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer type;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer taxable_fee;

	@Schema(description = "DB 原值（可 null）")
	public String identity_id;

	@Schema(description = "DB 原值（可 null）")
	public String identity_name;

	@Schema(description = "DB 原值（缺省 0）")
	public Integer total_tax;

	@Schema(description = "DB 原值（缺省 \"\"）")
	public String coupon_discount_desc;

	@Schema(description = "DB 原值（缺省 \"\"）")
	public String member_discount_desc;

	@Schema(description = "DB 原值（缺省 true）")
	public Boolean is_online_order;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long original_order_id;

	@Schema(description = "折扣明细数组（JSON 解析或 coupon/member 描述 + type 键）")
	public java.util.List<Object> discount_info;
}
