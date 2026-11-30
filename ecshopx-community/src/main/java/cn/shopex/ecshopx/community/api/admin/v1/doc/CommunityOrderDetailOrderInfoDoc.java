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
 * 仅 OpenAPI 文档；团购订单详情 orderInfo：NormalOrdersServiceOrderDataAssembler 125 键
 * + 详情装饰 20 + 社区装饰 6 + 员工购装饰 8 = 159 键上限（ziti_info/is_all_delivery/offline_pay_check_status/
 * subdistrict 标签/员工购 8 键等条件出现）。DataPass 遮罩开启时 mobile/receiver_* 脱敏、app_info.buttons 剔除 contact。
 */
@Schema(name = "CommunityOrderDetailOrderInfo", description = "订单信息（159 键上限；条件键逐一标注）")
public class CommunityOrderDetailOrderInfoDoc {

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

	// ── 详情装饰键（AdminNormalOrderDetailService / 状态派生）──

	@ArraySchema(
			schema = @Schema(implementation = CommunityOrderItemRowDoc.class),
			arraySchema = @Schema(description = "订单商品行（79 键上限；id 升序）"))
	public List<CommunityOrderItemRowDoc> items;

	@Schema(description = "可否申请取消：1 可 / 0 否（取消申请/重复取消设置判定）", example = "0")
	public Integer can_apply_cancel;

	@Schema(description = "可否申请售后（本接口 checkaftersales=false 恒 0）", example = "0")
	public Integer can_apply_aftersales;

	@Schema(description = "售后中退运费合计（本接口恒 0）", example = "0")
	public Integer refund_freight;

	@Schema(description = "可退运费（本接口=freight_fee）", example = "0")
	public Integer refund_freight_amount;

	@Schema(description = "达达配送信息（receipt_type=dada 时 15 键：id/order_id/company_id/dada_status(字符串)/"
			+ "dada_delivery_no/dada_cancel_from/dm_id/dm_name/dm_mobile/pickup_time/accept_time/delivered_time/"
			+ "create_time/update_time/delivery_length=0；否则 {}）", example = "{}")
	public Object dada;

	@Schema(description = "订单状态中文文案（等待成团/待支付/待自提/部分发货/退款处理中等，按状态/收货方式派生）", example = "待自提")
	public String order_status_msg;

	@Schema(description = "订单状态派生码（WAIT_GROUPS_SUCCESS/NOTPAY/PAYED_PENDING/PAYED_PARTAIL/WAIT_BUYER_CONFIRM 等）", example = "PAYED_PENDING")
	public String order_status_des;

	@Schema(description = "App 附加信息（9 键：status_info{main_status,child_status}/list_status_mag/"
			+ "detail_status{icon,main_msg,description,type}/buttons[{type,name}]/delivery_type_name/delivery_type_msg/"
			+ "order_class_name/terminal_info{msg,time}或null；community 追加 delivery_log[{time,msg,level,delivery_remark,pics}]；"
			+ "DataPass 遮罩时 buttons 剔除 contact）",
			example = "{\"status_info\":{\"main_status\":\"notship\",\"child_status\":\"\"},"
					+ "\"list_status_mag\":\"待自提\",\"detail_status\":{\"icon\":\"\",\"main_msg\":\"待自提\","
					+ "\"description\":\"\",\"type\":\"text\"},\"buttons\":[],\"delivery_type_name\":\"自提\","
					+ "\"delivery_type_msg\":\"门店自提\",\"order_class_name\":\"\",\"terminal_info\":null,"
					+ "\"delivery_log\":[{\"time\":1700000000,\"msg\":\"买家已下单\",\"level\":0,"
					+ "\"delivery_remark\":\"\",\"pics\":[]}]}")
	public Object app_info;

	@Schema(description = "预计获得积分（=get_points+bonus_points）", example = "20")
	public Integer estimate_get_points;

	@Schema(description = "发货模式：new 新发货 / old 旧发货（订单或任一商品有 delivery_code 即 old）", example = "new")
	public String delivery_type;

	@Schema(description = "新发货单 id（条件键：delivery_type=new 且存在 orders_delivery 行）", example = "1")
	public Object orders_delivery_id;

	@Schema(description = "是否整单发货（条件键：新发货行 package_type=batch）", example = "true")
	public Boolean is_all_delivery;

	@Schema(description = "物流公司名（delivery_corp 非空时=code；新发货行覆盖为 corp_name）", nullable = true)
	public String delivery_corp_name;

	@Schema(description = "自提点信息（条件键：receipt_type=ziti 且存在关联行；12 键 name/lng/lat/province/city/area/"
			+ "address/contract_phone/pickup_date/pickup_time(JSON 解析)/create_time/update_time）",
			example = "{\"name\":\"示例自提点\",\"lng\":\"121.47\",\"lat\":\"31.23\",\"province\":\"上海市\","
					+ "\"city\":\"上海市\",\"area\":\"黄浦区\",\"address\":\"示例路100号\","
					+ "\"contract_phone\":\"13800138000\",\"pickup_date\":\"2026-11-29\","
					+ "\"pickup_time\":null,\"create_time\":1700000000,\"update_time\":1700000000}")
	public Object ziti_info;

	@Schema(description = "自配 operator 手机（putIfAbsent 空串兜底）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配 operator 姓名（putIfAbsent 空串兜底）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "线下支付审核状态（条件键：pay_type=offline_pay；-1 → null，其余透传）", nullable = true)
	public Integer offline_pay_check_status;

	@Schema(description = "员工购信息（端口装饰；查无为 null；10 键 order_id/user_id/enterprise_id/activity_id/"
			+ "enterprise_name/type/employee_name/purchase_mode/purchase_mode_desc/activity_name）", nullable = true)
	public Object orders_purchase_info;

	@Schema(description = "剩余售后时间（本服务覆盖：非 DONE=0；DONE 且平台设置/完成时间缺失=-1；"
			+ "否则=售后边界秒−now，可为负）", example = "-1")
	public Integer latest_aftersale_time;

	// ── 员工购装饰（有 orders_rel_activity 行时）──

	@Schema(description = "员工购模式（条件键；空串归 null）", nullable = true)
	public String purchase_mode;

	@Schema(description = "员工购模式描述（条件键）", nullable = true)
	public String purchase_mode_desc;

	@Schema(description = "员工购活动 id（条件键）", example = "1")
	public Long employee_purchase_activity_id;

	@Schema(description = "员工购活动名（条件键；null 归空串）", example = "")
	public String employee_purchase_activity_name;

	@Schema(description = "企业 id（条件键：order_class=employee_purchase）", example = "1")
	public Long enterprise_id;

	@Schema(description = "活动 id（条件键：order_class=employee_purchase）", example = "1")
	public Long activity_id;

	@Schema(description = "是否共享门店库存（条件键：order_class=employee_purchase）", nullable = true)
	public Boolean if_share_store;

	@Schema(description = "关闭改价时间（条件键：order_class=employee_purchase）", nullable = true)
	public Integer close_modify_time;

	// ── 社区装饰键 ──

	@Schema(description = "店铺名称（distributor_info.name；自营=平台自营/自营店名）", example = "平台自营")
	public String distributor_name;

	@Schema(description = "店铺信息（75 键，见 CommunityOrderDistributorInfo；平台退运费设置=0 时 is_refund_freight 覆盖 0）")
	public CommunityOrderDistributorInfoDoc distributor_info;

	@Schema(description = "街道父级标签（条件键：subdistrict_parent_id 非 0；查无空串）", example = "示例街道")
	public String subdistrict_parent;

	@Schema(description = "街道标签（条件键：subdistrict_id 非 0；查无空串）", example = "示例居委")
	public String subdistrict;

	@Schema(description = "团购关联信息（18 键：order_id/company_id/chief_id/chief_name/chief_avatar/activity_id/"
			+ "activity_name/ziti_name/ziti_address/lng/lat/ziti_contact_user/ziti_contact_mobile/activity_trade_no/"
			+ "extra_data/created/updated/rebate_ratio；无关联 {}）",
			example = "{\"order_id\":1001,\"company_id\":1,\"chief_id\":5,\"chief_name\":\"张三\","
					+ "\"chief_avatar\":null,\"activity_id\":1,\"activity_name\":\"示例社区团购活动\","
					+ "\"ziti_name\":\"示例小区自提点\",\"ziti_address\":\"示例路100号\",\"lng\":\"121.47\","
					+ "\"lat\":\"31.23\",\"ziti_contact_user\":\"张三\",\"ziti_contact_mobile\":\"13800138000\","
					+ "\"activity_trade_no\":\"1127-1\",\"extra_data\":null,\"created\":1700000000,"
					+ "\"updated\":1700000000,\"rebate_ratio\":5}")
	public Object community_info;

	@Schema(description = "会员是否已注销/查无（getMemberInfo 空 → true）", example = "false")
	public Boolean user_delete;
}
