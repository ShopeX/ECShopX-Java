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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；团购订单列表行：assembler 125 键 + 列表装饰 29（含 pos_store_account_info/can_apply_cancel）
 * + 社区装饰 7 + user_delete = 163 键上限（trade/ziti_info/员工购 4 键等条件出现；
 * 与详情差异：trade 单对象非 tradeInfo、afterSale 无、can_apply_aftersales 按剩余售后判定、
 * sale_price 恒在、items 无 SKU 规格端口、subdistrict 标签恒在）。
 * DataPass 遮罩开启时 operator_desc/mobile/receiver_* 脱敏、buttons 剔除 contact 并前插 mark 备注按钮。
 */
@Schema(name = "CommunityOrderListRow", description = "团购订单列表行（163 键上限；条件键逐一标注）")
public class CommunityOrderListRowDoc {

	@Schema(description = "订单 id（**详情覆盖为字符串**）", nullable = true, example = "1001")
	public String order_id;

	@Schema(description = "订单标题", nullable = true)
	public String title;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "会员 id", nullable = true, example = "5")
	public Long user_id;

	@Schema(description = "act_id", nullable = true)
	public Long act_id;

	@Schema(description = "下单手机号（DataPass 遮罩开启时脱敏）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "commission_fee", nullable = true)
	public Integer commission_fee;

	@Schema(description = "运费（分；null 归 0）", nullable = true)
	public Integer freight_fee;

	@Schema(description = "freight_point", nullable = true)
	public Integer freight_point;

	@Schema(description = "freight_point_fee", nullable = true)
	public Integer freight_point_fee;

	@Schema(description = "freight_type", nullable = true)
	public String freight_type;

	@Schema(description = "商品总额（分）", nullable = true)
	public String item_fee;

	@Schema(description = "item_point", nullable = true)
	public Integer item_point;

	@Schema(description = "cost_fee", nullable = true)
	public Integer cost_fee;

	@Schema(description = "订单总额（分，字符串列）", nullable = true)
	public String total_fee;

	@Schema(description = "market_fee", nullable = true)
	public String market_fee;

	@Schema(description = "step_paid_fee", nullable = true)
	public Integer step_paid_fee;

	@Schema(description = "total_rebate", nullable = true)
	public Integer total_rebate;

	@Schema(description = "店铺 id（0 平台）", nullable = true, example = "0")
	public Long distributor_id;

	@Schema(description = "order_holder", nullable = true)
	public String order_holder;

	@Schema(description = "收货方式（ziti/dada/普通快递等）", nullable = true, example = "ziti")
	public String receipt_type;

	@Schema(description = "ziti_code", nullable = true)
	public Long ziti_code;

	@Schema(description = "shop_id", nullable = true)
	public Long shop_id;

	@Schema(description = "ziti_status", nullable = true)
	public String ziti_status;

	@Schema(description = "订单状态（NOTPAY 超时未付**合成改写为 CANCEL**；WAIT_GROUPS_SUCCESS/NOTPAY/PAYED/DONE/CANCEL 等）", nullable = true, example = "PAYED")
	public String order_status;

	@Schema(description = "order_source", nullable = true)
	public String order_source;

	@Schema(description = "order_type", nullable = true)
	public String order_type;

	@Schema(description = "订单业务类（community 社区团购等）", nullable = true, example = "community")
	public String order_class;

	@Schema(description = "auto_cancel_time", nullable = true)
	public String auto_cancel_time;

	@Schema(description = "距自动取消剩余秒（auto_cancel_time−now；无值按 0−now 为负）", nullable = true)
	public Long auto_cancel_seconds;

	@Schema(description = "auto_finish_time", nullable = true)
	public String auto_finish_time;

	@Schema(description = "is_distribution", nullable = true)
	public Boolean is_distribution;

	@Schema(description = "source_id", nullable = true)
	public Long source_id;

	@Schema(description = "monitor_id", nullable = true)
	public Long monitor_id;

	@Schema(description = "salesman_id", nullable = true)
	public Long salesman_id;

	@Schema(description = "delivery_corp", nullable = true)
	public String delivery_corp;

	@Schema(description = "delivery_corp_source", nullable = true)
	public String delivery_corp_source;

	@Schema(description = "delivery_code", nullable = true)
	public String delivery_code;

	@Schema(description = "delivery_img", nullable = true)
	public String delivery_img;

	@Schema(description = "发货状态", nullable = true)
	public String delivery_status;

	@Schema(description = "取消状态", nullable = true)
	public String cancel_status;

	@Schema(description = "delivery_time", nullable = true)
	public Integer delivery_time;

	@Schema(description = "完成时间（Unix 秒或毫秒）", nullable = true)
	public Long end_time;

	@Schema(description = "完成日期描述（end_time 格式化；≤0 空串）", nullable = true)
	public String end_date;

	@Schema(description = "收货人（遮罩开启时脱敏）", nullable = true)
	public String receiver_name;

	@Schema(description = "收货手机（遮罩开启时脱敏）", nullable = true)
	public String receiver_mobile;

	@Schema(description = "receiver_zip", nullable = true)
	public String receiver_zip;

	@Schema(description = "receiver_state", nullable = true)
	public String receiver_state;

	@Schema(description = "receiver_city", nullable = true)
	public String receiver_city;

	@Schema(description = "receiver_district", nullable = true)
	public String receiver_district;

	@Schema(description = "收货地址（遮罩开启时脱敏）", nullable = true)
	public String receiver_address;

	@Schema(description = "会员优惠（分；null 归 0）", nullable = true)
	public Integer member_discount;

	@Schema(description = "券优惠（分；null 归 0）", nullable = true)
	public Integer coupon_discount;

	@Schema(description = "优惠合计（分；0/null 时取会员+券优惠之和）", nullable = true)
	public Integer discount_fee;

	@Schema(description = "下单时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;

	@Schema(description = "fee_type", nullable = true)
	public String fee_type;

	@Schema(description = "fee_rate", nullable = true)
	public Float fee_rate;

	@Schema(description = "fee_symbol", nullable = true)
	public String fee_symbol;

	@Schema(description = "人民币汇率换算总额（分，计算值）", nullable = true)
	public Integer cny_fee;

	@Schema(description = "point", nullable = true)
	public Integer point;

	@Schema(description = "支付方式", nullable = true)
	public String pay_type;

	@Schema(description = "支付渠道", nullable = true)
	public String pay_channel;

	@Schema(description = "买家备注", nullable = true)
	public String remark;

	@Schema(description = "店铺备注", nullable = true)
	public String distributor_remark;

	@Schema(description = "third_params", nullable = true)
	public String third_params;

	@Schema(description = "发票信息（空串归 null）", nullable = true)
	public String invoice;

	@Schema(description = "send_point", nullable = true)
	public Integer send_point;

	@Schema(description = "is_rate", nullable = true)
	public Boolean is_rate;

	@Schema(description = "is_invoiced", nullable = true)
	public Boolean is_invoiced;

	@Schema(description = "invoice_number", nullable = true)
	public String invoice_number;

	@Schema(description = "audit_status", nullable = true)
	public String audit_status;

	@Schema(description = "audit_msg", nullable = true)
	public String audit_msg;

	@Schema(description = "point_fee", nullable = true)
	public Integer point_fee;

	@Schema(description = "point_use", nullable = true)
	public Integer point_use;

	@Schema(description = "uppoint_use", nullable = true)
	public Integer uppoint_use;

	@Schema(description = "point_up_use", nullable = true)
	public Integer point_up_use;

	@Schema(description = "支付状态", nullable = true, example = "PAYED")
	public String pay_status;

	@Schema(description = "get_points", nullable = true)
	public Integer get_points;

	@Schema(description = "bonus_points", nullable = true)
	public Integer bonus_points;

	@Schema(description = "get_point_type", nullable = true)
	public Integer get_point_type;

	@Schema(description = "pack", nullable = true)
	public String pack;

	@Schema(description = "is_shopscreen", nullable = true)
	public Boolean is_shopscreen;

	@Schema(description = "is_logistics", nullable = true)
	public Boolean is_logistics;

	@Schema(description = "is_profitsharing", nullable = true)
	public Integer is_profitsharing;

	@Schema(description = "profitsharing_status", nullable = true)
	public Integer profitsharing_status;

	@Schema(description = "order_auto_close_aftersales_time", nullable = true)
	public Integer order_auto_close_aftersales_time;

	@Schema(description = "profitsharing_rate", nullable = true)
	public Integer profitsharing_rate;

	@Schema(description = "bind_auth_code", nullable = true)
	public String bind_auth_code;

	@Schema(description = "extra_points", nullable = true)
	public Integer extra_points;

	@Schema(description = "sale_salesman_distributor_id", nullable = true)
	public Long sale_salesman_distributor_id;

	@Schema(description = "bind_salesman_id", nullable = true)
	public Long bind_salesman_id;

	@Schema(description = "bind_salesman_distributor_id", nullable = true)
	public Long bind_salesman_distributor_id;

	@Schema(description = "chat_id", nullable = true)
	public String chat_id;

	@Schema(description = "is_consumption", nullable = true)
	public Integer is_consumption;

	@Schema(description = "app_pay_type", nullable = true)
	public String app_pay_type;

	@Schema(description = "App 支付方式描述（JSON 字符串；无映射 \"{}\"）", nullable = true)
	public String app_pay_type_desc;

	@Schema(description = "merchant_id", nullable = true)
	public Long merchant_id;

	@Schema(description = "subdistrict_parent_id", nullable = true)
	public Long subdistrict_parent_id;

	@Schema(description = "subdistrict_id", nullable = true)
	public Long subdistrict_id;

	@Schema(description = "building_number", nullable = true)
	public String building_number;

	@Schema(description = "house_number", nullable = true)
	public String house_number;

	@Schema(description = "operator_id", nullable = true)
	public Integer operator_id;

	@Schema(description = "left_aftersales_num", nullable = true)
	public Integer left_aftersales_num;

	@Schema(description = "source_from", nullable = true)
	public String source_from;

	@Schema(description = "self_delivery_status", nullable = true)
	public String self_delivery_status;

	@Schema(description = "self_delivery_operator_id", nullable = true)
	public Long self_delivery_operator_id;

	@Schema(description = "self_delivery_fee", nullable = true)
	public Integer self_delivery_fee;

	@Schema(description = "self_delivery_time", nullable = true)
	public Integer self_delivery_time;

	@Schema(description = "supplier_id", nullable = true)
	public Integer supplier_id;

	@Schema(description = "self_delivery_end_time", nullable = true)
	public Long self_delivery_end_time;

	@Schema(description = "offline_payment_status", nullable = true)
	public Integer offline_payment_status;

	@Schema(description = "prescription_status", nullable = true)
	public Integer prescription_status;

	@Schema(description = "invoice_status", nullable = true)
	public String invoice_status;

	@Schema(description = "dm_point_preid", nullable = true)
	public String dm_point_preid;

	@Schema(description = "type", nullable = true)
	public Integer type;

	@Schema(description = "taxable_fee", nullable = true)
	public Integer taxable_fee;

	@Schema(description = "identity_id", nullable = true)
	public String identity_id;

	@Schema(description = "identity_name", nullable = true)
	public String identity_name;

	@Schema(description = "total_tax", nullable = true)
	public Integer total_tax;

	@Schema(description = "券优惠描述（null 归空串）", nullable = true)
	public String coupon_discount_desc;

	@Schema(description = "会员优惠描述（null 归空串）", nullable = true)
	public String member_discount_desc;

	@Schema(description = "是否线上单（\"1\"/\"0\" 字符串；null 按 \"1\"）", nullable = true)
	public String is_online_order;

	@Schema(description = "original_order_id", nullable = true)
	public Long original_order_id;

	@Schema(description = "优惠明细数组（discount_info JSON 或券/会员 desc 解析带 type；无 []）", nullable = true)
	public List<Object> discount_info;


	// ── 列表装饰键（AdminNormalOrderListRowDecorator）──

	@ArraySchema(
			schema = @Schema(implementation = CommunityOrderItemRowDoc.class),
			arraySchema = @Schema(description = "订单商品行（列表变体：sale_price 恒在=price 后被 items 现价覆盖；无 item_spec SKU 端口；id 升序）"))
	public List<CommunityOrderItemRowDoc> items;

	@Schema(description = "最新交易（条件键：有交易时 50 键，见 CommunityOrderTradeRow；无交易 {}）")
	public CommunityOrderTradeRowDoc trade;

	@Schema(description = "取消申请（cancel_status 非 NO_APPLY 且存在行时 9 键：cancel_id/order_id/company_id/cancel_from/"
			+ "cancel_reason/refund_status/progress/create_time/update_time；否则 {}）", example = "{}")
	public Object cancelData;

	@Schema(description = "可否申请取消：1 可 / 0 否", example = "0")
	public Integer can_apply_cancel;

	@Schema(description = "可否申请售后：剩余售后次数>0 且未过售后关闭时间且非 CANCEL → 1，否则 0", example = "1")
	public Integer can_apply_aftersales;

	@Schema(description = "售后中退运费合计（列表恒 0）", example = "0")
	public Integer refund_freight;

	@Schema(description = "可退运费（列表=freight_fee）", example = "0")
	public Integer refund_freight_amount;

	@Schema(description = "达达配送信息（receipt_type=dada 且有行时 15 键，同详情 dada；否则 {}）", example = "{}")
	public Object dada;

	@Schema(description = "订单状态中文文案（同详情派生）", example = "待自提")
	public String order_status_msg;

	@Schema(description = "订单状态派生码（同详情）", example = "PAYED_PENDING")
	public String order_status_des;

	@Schema(description = "App 附加信息（9 键同详情 app_info，无 delivery_log；遮罩时 buttons 剔除 contact 并前插 "
			+ "{type:mark,name:备注}）", example = "{\"status_info\":{\"main_status\":\"notship\",\"child_status\":\"\"},"
			+ "\"list_status_mag\":\"待自提\",\"buttons\":[],\"terminal_info\":null}")
	public Object app_info;

	@Schema(description = "预计获得积分（=get_points+bonus_points）", example = "20")
	public Integer estimate_get_points;

	@Schema(description = "发货模式 new/old（同详情）", example = "new")
	public String delivery_type;

	@Schema(description = "新发货单 id（delivery_type=new 恒在；无行空串）", example = "")
	public Object orders_delivery_id;

	@Schema(description = "是否整单发货（new 恒在：有行布尔/无行空串）", example = "")
	public Object is_all_delivery;

	@Schema(description = "物流公司名（delivery_corp 非空=code；新发货行覆盖 corp_name/无行空串）", nullable = true)
	public String delivery_corp_name;

	@Schema(description = "自提点信息（条件键：receipt_type=ziti 且有行；12 键同详情 ziti_info）", example = "{}")
	public Object ziti_info;

	@Schema(description = "自配 operator 手机（装饰查 operators 覆盖；无空串）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配 operator 姓名（同上）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "线下支付审核状态（条件键：pay_type=offline_pay；-1→null）", nullable = true)
	public Integer offline_pay_check_status;

	@Schema(description = "剩余售后时间（列表装饰恒 0）", example = "0")
	public Integer latest_aftersale_time;

	@Schema(description = "处方数据（prescription_status>0 且有处方行时 37 键 orders_prescription 直映射"
			+ "（id/order_id/diagnosis_id/user_id/company_id/distributor_id/prescription_id/hospital_name/kuaizhen_store_id/"
			+ "kuaizhen_store_name/kuaizhen_diagnosis_id/doctor_sign_time/doctor_office/doctor_id/doctor_name/user_family_name/"
			+ "user_family_phone/user_family_age/user_family_gender/user_family_id_card/tags/status/memo/remarks/reason/"
			+ "dst_file_path/serial_no/drug_rsp_list(JSON 解析)/audit_status/audit_time/audit_reason/audit_apothecary_name/"
			+ "is_deleted/delete_time/created/updated）；否则 []）", example = "[]")
	public Object prescription_data;

	@Schema(description = "问诊数据（prescription_status>0 且有问诊行时 30 键 orders_diagnosis 直映射"
			+ "（id/order_id/user_id/company_id/kuaizhen_store_id/distributor_id/service_type/is_examine/is_pregnant_woman/"
			+ "is_lactation/souce_from/user_family_name/user_family_id_card/user_family_age/user_family_gender/user_family_phone/"
			+ "relationship/before_ai_data_list/prescription_status/prescription_refuse_reason/location_url/status/end_time/"
			+ "cancel_time/doctor_office/doctor_name/hospital_name/first_visit_list/created/updated）；否则 []）", example = "[]")
	public Object diagnosis_data;

	@Schema(description = "POS 门店账号信息（pos_store_account_id>0 且查有时 7 键：id/employee_no/name/mobile/role/"
			+ "distributor_id/status；否则 {}）", example = "{}")
	public Object pos_store_account_info;

	@Schema(description = "街道父级标签（恒在；无 id/查无空串）", example = "")
	public String subdistrict_parent;

	@Schema(description = "街道标签（恒在；无 id/查无空串）", example = "")
	public String subdistrict;

	@Schema(description = "员工购模式（条件键：有员工购信息；空串归 null）", nullable = true)
	public String purchase_mode;

	@Schema(description = "员工购模式描述（条件键：prepaid_point 预充点数 / cash 现金 / 空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "员工购活动 id（条件键；null 归 0）", example = "0")
	public Long employee_purchase_activity_id;

	@Schema(description = "员工购活动名（条件键；null 归空串）", example = "")
	public String employee_purchase_activity_name;

	// ── 社区装饰键（CommunityOrderListRowEnricher）──

	@Schema(description = "团购关联信息（18 键同详情 community_info + 条件 activity_status（活动行存在时）；"
			+ "extra_data JSON 解析；activity_name 活动行覆盖；无关联 {}）",
			example = "{\"order_id\":1001,\"company_id\":1,\"chief_id\":5,\"chief_name\":\"张三\","
					+ "\"activity_id\":1,\"activity_name\":\"示例社区团购活动\",\"activity_status\":\"public\","
					+ "\"rebate_ratio\":5}")
	public Object community_info;

	@Schema(description = "会员信息（user_id>0 查 members+members_info：29 会员表键（user_id/company_id/grade_id/mobile/"
			+ "region_mobile/mobile_country_code/user_card_code/offline_card_code/inviter_id/source_from/source_id/monitor_id/"
			+ "latest_source_id/latest_monitor_id/authorizer_appid/use_point/wxa_appid/alipay_appid/created/updated/disabled/"
			+ "remarks/third_data/reg_distributor/reg_salesperson/fp_salesperson/has_fp/is_become_friend/op_distributor）"
			+ "+20 会员扩展键（username/name/avatar/sex/birthday/address/email/industry/income/edu_background/habbit/"
			+ "have_consume/other_params/isGetWxInfo/dm_member_id/dm_card_no 等，重叠 4 键覆盖）"
			+ "+requestFields/datapassRequestFields 恒 []；查无 {}）",
			example = "{\"user_id\":5,\"company_id\":1,\"username\":\"张三\",\"avatar\":null,"
					+ "\"requestFields\":[],\"datapassRequestFields\":[]}")
	public Object member;

	@Schema(description = "来源名称（source_id>0 查 source 名，查无/无「-」）", example = "-")
	public String source_name;

	@Schema(description = "店铺信息（75 键同详情 distributor_info；distributor_id>0 查无 {}；平台退运费=0 覆盖）")
	public CommunityOrderDistributorInfoDoc distributor_info;

	@Schema(description = "店铺名称（distributor_info.name；查无空串）", example = "平台自营")
	public String distributor_name;

	@Schema(description = "员工购关联（orders_rel_activity 行 7 键：order_id/company_id/enterprise_id/activity_id/user_id/"
			+ "if_share_store/close_modify_time；无行 null）", nullable = true)
	public Object orders_purchase_info;

	@Schema(description = "商品总件数（Σ items.num）", example = "2")
	public Integer total_num;

	@Schema(description = "会员是否已注销/查无（applyUserDeleteFlags）", example = "false")
	public Boolean user_delete;
}
