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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；管理端订单详情 orderInfo（**163 键上限**）。
 * 基础 126 键（NormalOrdersServiceOrderDataAssembler.toServiceOrderData，与 OrdersFapiaolistOrderInfo 同源已验证）
 * + buildOrderBundle(checkaftersales=true) 追加 27 键
 * + AdminOrderDetailService 覆盖 6 键（user_delete/salespersonInfo/pos_store_account_info/
 * sale_salesman_distributor_info/distributor_name/distributor_info）
 * + PHP parity 追加 7 键（subdistrict_parent/subdistrict/offline_pay_name〔条件〕/point_freight_fee/
 * item_total_fee/promotion_discount/item_fee_new）− parity 移除 3 键（coupon_discount_desc/member_discount_desc/original_order_id）。
 * parity normalizeOrderScalars:356-396：13 个 ID 键字符串化（null→"0"）；act_id 0→null；
 * delivery_corp/delivery_code null→""；third_params null→[]；fee_rate 整数值→int；estimate_get_points/item_total_fee 字符串化；
 * app_pay_type_desc 配置映射或默认「微信小程序」；delivery_type=new 时 orders_delivery_id/delivery_corp_name/is_all_delivery 缺省兜底。
 * checkaftersales=true：can_apply_aftersales 0/1（delivery_status=PENDING 或 order_status=CANCEL 阻断）、
 * refund_freight=售后中(状态0/1/2)退运费合计、refund_freight_amount=freight_fee−合计。
 * DataPass 遮罩（x-datapass-block 真值）：mobile/receiver_name/receiver_mobile/receiver_address 脱敏、app_info.buttons 剔除 contact。
 * supplier 会话：items 过滤 + order_status/delivery_status/cancel_status 按 supplier_order 行覆写 + 状态文案重算。
 */
@Schema(name = "OrdersOrderDetailOrderInfo", description = "订单信息（163 键上限；条件键逐一标注）")
public class OrdersOrderDetailOrderInfoDoc {

	// ── 基础 126 键（parity 终态）──

	@Schema(description = "订单号（**字符串**，trim 后覆写）", example = "202311010001")
	public String order_id;

	@Schema(description = "订单标题（可 null）", example = "示例商品")
	public String title;

	@Schema(description = "公司 ID（**parity 字符串化**）", example = "1")
	public String company_id;

	@Schema(description = "用户 ID（**parity 字符串化**）", example = "1")
	public String user_id;

	@Schema(description = "营销活动 ID（**parity：0/null → null**）", example = "0")
	public Long act_id;

	@Schema(description = "手机号（DataPass 遮罩时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "佣金（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "运费（分；null 归一 0）", example = "0")
	public Integer freight_fee;

	@Schema(description = "运费使用的积分", example = "0")
	public Integer freight_point;

	@Schema(description = "运费积分抵扣金额（分）", example = "0")
	public Integer freight_point_fee;

	@Schema(description = "运费类型：cash/point", example = "cash")
	public String freight_type;

	@Schema(description = "商品金额（分，**字符串**）", example = "100")
	public String item_fee;

	@Schema(description = "商品消费总积分", example = "0")
	public Integer item_point;

	@Schema(description = "商品成本价（分）", example = "0")
	public Integer cost_fee;

	@Schema(description = "订单金额（分，**字符串**）", example = "90")
	public String total_fee;

	@Schema(description = "销售价总金额（分，**字符串**；可 null）", example = "100")
	public String market_fee;

	@Schema(description = "分阶段付款已支付金额（分）", example = "0")
	public Integer step_paid_fee;

	@Schema(description = "订单总分销金额（分）", example = "0")
	public Integer total_rebate;

	@Schema(description = "分销商 ID（**parity 字符串化**）", example = "0")
	public String distributor_id;

	@Schema(description = "订单归属：self/distributor/supplier/self_supplier", example = "self")
	public String order_holder;

	@Schema(description = "收货方式：logistics/ziti/dada/merchant", example = "logistics")
	public String receipt_type;

	@Schema(description = "店铺自提码（**parity 字符串化**）", example = "0")
	public String ziti_code;

	@Schema(description = "门店 ID（**parity 字符串化**）", example = "0")
	public String shop_id;

	@Schema(description = "自提状态：PENDING/DONE/NOTZITI/APPROVE", example = "NOTZITI")
	public String ziti_status;

	@Schema(description = "订单状态（NOTPAY 超时合成 CANCEL；supplier 会话按 supplier_order 覆写）", example = "PAYED")
	public String order_status;

	@Schema(description = "订单来源：member/shop/salesperson", example = "member")
	public String order_source;

	@Schema(description = "订单类型（normal 等）", example = "normal")
	public String order_type;

	@Schema(description = "订单种类：normal/groups/community/bargain/seckill/shopguide/pointsmall/excard 等", example = "normal")
	public String order_class;

	@Schema(description = "自动取消时间（字符串秒）", example = "0")
	public String auto_cancel_time;

	@Schema(description = "自动取消剩余秒（可为负）", example = "-1700000000")
	public Long auto_cancel_seconds;

	@Schema(description = "自动完成时间（字符串；可 null）", example = "0")
	public String auto_finish_time;

	@Schema(description = "是否分销订单", example = "false")
	public Boolean is_distribution;

	@Schema(description = "订单来源 ID（可 null）", example = "0")
	public Long source_id;

	@Schema(description = "订单监控页面 ID（可 null）", example = "0")
	public Long monitor_id;

	@Schema(description = "导购员 ID（**parity 字符串化**）", example = "0")
	public String salesman_id;

	@Schema(description = "POS 经手账号（null 归一 0）", example = "0")
	public Long pos_store_account_id;

	@Schema(description = "快递公司编码（parity null→\"\"；delivery_type=new 有发货单时覆写）", example = "SF")
	public String delivery_corp;

	@Schema(description = "快递代码来源（可 null）", example = "kuaidi100")
	public String delivery_corp_source;

	@Schema(description = "快递单号（parity null→\"\"；新发货单覆写）", example = "SF1234567890")
	public String delivery_code;

	@Schema(description = "快递发货凭证（可 null）", example = "")
	public String delivery_img;

	@Schema(description = "发货状态：DONE/PENDING/PARTAIL（supplier 会话可覆写）", example = "PENDING")
	public String delivery_status;

	@Schema(description = "取消状态：NO_APPLY_CANCEL/WAIT_PROCESS/REFUND_PROCESS/SUCCESS/FAILS（supplier 会话可覆写）", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "发货时间（Unix 秒；可 null）", example = "1700000000")
	public Integer delivery_time;

	@Schema(description = "订单完成时间（Unix 秒；可 null）", example = "0")
	public Long end_time;

	@Schema(description = "完成时间格式化（null/≤0 → 空串）", example = "")
	public String end_date;

	@Schema(description = "收货人姓名（遮罩时脱敏）", example = "张三")
	public String receiver_name;

	@Schema(description = "收货人手机号（遮罩时脱敏）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "收货人邮编（可 null）", example = "200000")
	public String receiver_zip;

	@Schema(description = "收货人省份（可 null）", example = "上海市")
	public String receiver_state;

	@Schema(description = "收货人城市（可 null）", example = "上海市")
	public String receiver_city;

	@Schema(description = "收货人地区（可 null）", example = "浦东新区")
	public String receiver_district;

	@Schema(description = "收货人详细地址（遮罩时脱敏）", example = "示例路 1 号")
	public String receiver_address;

	@Schema(description = "会员折扣金额（分；null 归一 0）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券抵扣金额（分；null 归一 0）", example = "10")
	public Integer coupon_discount;

	@Schema(description = "订单优惠金额（分；null/0 归一 member+coupon）", example = "10")
	public Integer discount_fee;

	@Schema(description = "订单创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "订单更新时间（Unix 秒；可 null）", example = "1700000000")
	public Integer update_time;

	@Schema(description = "货币类型（缺省 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "货币汇率（parity 整数值归一 int）", example = "1")
	public Float fee_rate;

	@Schema(description = "货币符号（缺省 ￥）", example = "￥")
	public String fee_symbol;

	@Schema(description = "人民币金额（分；round(fee_rate×total_fee)）", example = "90")
	public Integer cny_fee;

	@Schema(description = "消费积分", example = "0")
	public Integer point;

	@Schema(description = "支付方式", example = "wechat")
	public String pay_type;

	@Schema(description = "adapay 支付渠道（可 null）", example = "")
	public String pay_channel;

	@Schema(description = "订单备注（可 null）", example = "")
	public String remark;

	@Schema(description = "商家备注", example = "")
	public String distributor_remark;

	@Schema(description = "第三方特殊字段 JSON 字符串（**parity null→[]**）", example = "")
	public Object third_params;

	@Schema(description = "发票信息 JSON 字符串（空串归一 null）", example = "")
	public String invoice;

	@Schema(description = "是否分发积分：0/1", example = "0")
	public Integer send_point;

	@Schema(description = "是否评价", example = "false")
	public Boolean is_rate;

	@Schema(description = "是否已开发票", example = "false")
	public Boolean is_invoiced;

	@Schema(description = "发票号（可 null）", example = "")
	public String invoice_number;

	@Schema(description = "跨境审核状态：approved/processing/rejected", example = "processing")
	public String audit_status;

	@Schema(description = "审核意见", example = "正在审核订单")
	public String audit_msg;

	@Schema(description = "积分抵扣金额（分）", example = "0")
	public Integer point_fee;

	@Schema(description = "积分抵扣使用的积分数", example = "0")
	public Integer point_use;

	@Schema(description = "积分抵扣商家补贴的积分数", example = "0")
	public Integer uppoint_use;

	@Schema(description = "积分抵扣使用的积分升值数", example = "0")
	public Integer point_up_use;

	@Schema(description = "支付状态：NOTPAY/PAYED/ADVANCE_PAY/TAIL_PAY", example = "PAYED")
	public String pay_status;

	@Schema(description = "订单获取积分", example = "0")
	public Integer get_points;

	@Schema(description = "购物赠送积分", example = "0")
	public Integer bonus_points;

	@Schema(description = "获取积分类型：0 完成时送 / 1 下单时计算送", example = "0")
	public Integer get_point_type;

	@Schema(description = "包装（可 null）", example = "")
	public String pack;

	@Schema(description = "是否门店订单", example = "false")
	public Boolean is_shopscreen;

	@Schema(description = "门店缺货商品总部快递发货", example = "false")
	public Boolean is_logistics;

	@Schema(description = "是否分账订单：1 不分账 / 2 分账", example = "1")
	public Integer is_profitsharing;

	@Schema(description = "分账状态：1 未分账 / 2 已分账", example = "1")
	public Integer profitsharing_status;

	@Schema(description = "自动关闭售后时间（Unix 秒）", example = "0")
	public Integer order_auto_close_aftersales_time;

	@Schema(description = "分账费率（可 null）", example = "0")
	public Integer profitsharing_rate;

	@Schema(description = "订单验证码（可 null）", example = "")
	public String bind_auth_code;

	@Schema(description = "订单获取额外积分", example = "0")
	public Integer extra_points;

	@Schema(description = "销售导购店铺 ID（**parity 字符串化**）", example = "0")
	public String sale_salesman_distributor_id;

	@Schema(description = "绑定导购员 ID（**parity 字符串化**）", example = "0")
	public String bind_salesman_id;

	@Schema(description = "绑定导购店铺 ID（**parity 字符串化**）", example = "0")
	public String bind_salesman_distributor_id;

	@Schema(description = "客户群 ID（可 null）", example = "")
	public String chat_id;

	@Schema(description = "是否已处理增加消费金额：0/1", example = "0")
	public Integer is_consumption;

	@Schema(description = "支付类型 01-13（见域注释）", example = "07")
	public String app_pay_type;

	@Schema(description = "支付类型描述（parity：配置映射优先，否则空/\"{}\" → 默认「微信小程序」）", example = "微信小程序")
	public String app_pay_type_desc;

	@Schema(description = "商户 ID（**parity 字符串化**）", example = "0")
	public String merchant_id;

	@Schema(description = "街道 ID（**parity 字符串化**）", example = "0")
	public String subdistrict_parent_id;

	@Schema(description = "社区 ID（**parity 字符串化**）", example = "0")
	public String subdistrict_id;

	@Schema(description = "楼栋号", example = "")
	public String building_number;

	@Schema(description = "门牌号", example = "")
	public String house_number;

	@Schema(description = "操作者 ID", example = "0")
	public Integer operator_id;

	@Schema(description = "剩余可申请售后的数量（订单级存储列）", example = "0")
	public Integer left_aftersales_num;

	@Schema(description = "订单来源端：pc/h5/wxapp/aliapp/unknow/dianwu（可 null）", example = "wxapp")
	public String source_from;

	@Schema(description = "自配送状态：CONFIRMING/RECEIVEORDER/PACKAGED/DELIVERING/DONE/NOTMERCHANT", example = "NOTMERCHANT")
	public String self_delivery_status;

	@Schema(description = "自配送员 ID（**parity 字符串化**）", example = "0")
	public String self_delivery_operator_id;

	@Schema(description = "自配送费用（分）", example = "0")
	public Integer self_delivery_fee;

	@Schema(description = "自配送预约时间（Unix 秒）", example = "0")
	public Integer self_delivery_time;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplier_id;

	@Schema(description = "自配送送达时间（Unix 秒；可 null）", example = "0")
	public Long self_delivery_end_time;

	@Schema(description = "线下支付状态：-1/0/1/2/9", example = "-1")
	public Integer offline_payment_status;

	@Schema(description = "开方状态：0 不需要 / 1 未开方 / 2 已开方", example = "0")
	public Integer prescription_status;

	@Schema(description = "开票状态：DONE/PENDING/PARTAIL", example = "PENDING")
	public String invoice_status;

	@Schema(description = "达摩积分预扣 ID（可 null）", example = "")
	public String dm_point_preid;

	@Schema(description = "订单类型：0 普通 / 1 跨境", example = "0")
	public Integer type;

	@Schema(description = "计税总价（分）", example = "0")
	public Integer taxable_fee;

	@Schema(description = "身份证号码（可 null）", example = "")
	public String identity_id;

	@Schema(description = "身份证姓名（可 null）", example = "")
	public String identity_name;

	@Schema(description = "总税费（分）", example = "0")
	public Integer total_tax;

	@Schema(description = "是否线上订单（**\"1\"/\"0\" 字符串**；null 归一 \"1\"）", example = "1")
	public String is_online_order;

	@Schema(
			description = "订单优惠详情数组（存储 JSON 透传，键名运行时决定；证实键 type/info/rule/discount_fee；无 → []）",
			example = "[{\"type\":\"coupon_discount\",\"info\":\"满减\",\"rule\":\"满减\",\"discount_fee\":10}]")
	public List<Map<String, Object>> discount_info;

	// ── buildOrderBundle(checkaftersales=true) 追加 27 键 ──

	@Schema(description = "订单商品行数组（行 ID 升序；78 键上限见 OrdersOrderDetailItem；supplier 会话仅保留匹配行）")
	public List<OrdersOrderDetailItemDoc> items;

	@Schema(description = "可否申请取消：0/1（NOTPAY/PAYED → 1；取消中且非驳回/非 FAILS → 0；repeat_cancel 设置影响）", example = "1")
	public Integer can_apply_cancel;

	@Schema(description = "可否申请售后：0/1（任一商品有剩余售后/仅退款配额且未超时关闭 → 1；delivery_status=PENDING 或 order_status=CANCEL 阻断 → 0）", example = "1")
	public Integer can_apply_aftersales;

	@Schema(description = "已退运费（分；售后中〔状态 0/1/2〕主单 freight 合计）", example = "0")
	public Integer refund_freight;

	@Schema(description = "可退运费（分；freight_fee − refund_freight）", example = "0")
	public Integer refund_freight_amount;

	@Schema(description = "达达同城配信息（receipt_type=dada 且行存在 → 15 键对象〔见 OrdersFapiaolistDada〕；**空 {} 被 parity 归一为 []**）")
	public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistDadaDoc dada;

	@Schema(description = "订单状态文案（按 order_status/receipt_type/dada_status 解析）", example = "已付款待发货")
	public String order_status_msg;

	@Schema(description = "APP 展示附加信息（9 键：8 键状态/按钮/文案 + delivery_log 时间线）")
	public OrdersOrderDetailAppInfoDoc app_info;

	@Schema(description = "快递公司名称（条件键：delivery_corp 非空 = 编码值；新发货单取 corp_name；delivery_type=new 缺省兜底空串）", example = "SF")
	public String delivery_corp_name;

	@Schema(description = "最晚售后时间（buildOrderBundle 恒 0）", example = "0")
	public Integer latest_aftersale_time;

	@Schema(description = "预计获取积分（get_points+bonus_points；**parity 字符串化**）", example = "0")
	public String estimate_get_points;

	@Schema(description = "发货模式：new 无单号 / old 订单或商品行有单号", example = "new")
	public String delivery_type;

	@Schema(description = "发货单主键（条件键：delivery_type=new；有发货单 Long，否则 parity 兜底空串）", example = "1")
	public Object orders_delivery_id;

	@Schema(description = "是否整单发货（delivery_type=new：发货单 package_type=batch；无发货单 parity 兜底 false）", example = "true")
	public Boolean is_all_delivery;

	@Schema(description = "自提点信息（条件键：receipt_type=ziti 且行存在；12 键见 OrdersFapiaolistZiti）")
	public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistZitiDoc ziti_info;

	@Schema(description = "自配送员手机号（缺省空串）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配送员姓名（缺省空串）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "线下支付审核状态（条件键：pay_type=offline_pay；-1 → null，否则同 offline_payment_status）", example = "0")
	public Integer offline_pay_check_status;

	@Schema(description = "企业购信息（10 键对象或 null；见 OrdersFapiaolistPurchase）")
	public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistPurchaseDoc orders_purchase_info;

	@Schema(description = "企业购购买方式（条件键：企业购行存在；cash/prepaid_point；空白 → null）", example = "cash")
	public String purchase_mode;

	@Schema(description = "购买方式文案（条件键：现金/预充点数/空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "企业购活动 ID（条件键）", example = "0")
	public Long employee_purchase_activity_id;

	@Schema(description = "企业购活动名称（条件键；null → 空串）", example = "")
	public String employee_purchase_activity_name;

	@Schema(description = "企业 ID（条件键：order_class=employee_purchase）", example = "0")
	public Long enterprise_id;

	@Schema(description = "活动 ID（条件键：order_class=employee_purchase）", example = "0")
	public Long activity_id;

	@Schema(description = "是否共享门店库存（条件键：order_class=employee_purchase）", example = "false")
	public Boolean if_share_store;

	@Schema(description = "关闭修改时间（条件键：order_class=employee_purchase；Unix 秒或 null）", example = "0")
	public Integer close_modify_time;

	// ── AdminOrderDetailService 覆盖 6 键 ──

	@Schema(description = "会员是否已注销/查无（getMemberInfo 空 → true）", example = "false")
	public Boolean user_delete;

	@Schema(description = "导购员信息（salesman_id>0 且查得 → 5 键对象〔见 OrdersOrderDetailSalespersonInfo〕；否则 **[]**）")
	public OrdersOrderDetailSalespersonInfoDoc salespersonInfo;

	@Schema(description = "POS 经手账号信息（pos_store_account_id>0 且查得 → 7 键对象〔见 OrdersOrderDetailPosStoreAccountInfo〕；否则 {}）")
	public OrdersOrderDetailPosStoreAccountInfoDoc pos_store_account_info;

	@Schema(description = "销售导购店铺信息（sale_salesman_distributor_id>0 且查得 → 77 键 formatted 行〔见 OrdersOrderDetailSaleDistributorInfo〕；否则 **[]**）")
	public OrdersOrderDetailSaleDistributorInfoDoc sale_salesman_distributor_info;

	@Schema(description = "店铺名称（distributor_info.name；自营=平台自营/自营店名）", example = "示例店铺")
	public String distributor_name;

	@Schema(description = "店铺信息（77 键上限，见 OrdersOrderDetailDistributorInfo；与 data.distributor 同一对象）")
	public OrdersOrderDetailDistributorInfoDoc distributor_info;

	// ── PHP parity 追加 7 键 ──

	@Schema(description = "街道父级标签（subdistrict_parent_id>0 查 label；否则空串）", example = "示例街道")
	public String subdistrict_parent;

	@Schema(description = "街道标签（subdistrict_id>0 查 label；否则空串）", example = "示例居委")
	public String subdistrict;

	@Schema(description = "线下支付名称（条件键：pay_type=offline_pay；Redis zh-CN 设置 pay_name，名称覆盖键优先；可 null）", example = "线下支付")
	public String offline_pay_name;

	@Schema(description = "积分抵扣运费（分；point_fee>0 且 freight_fee>0 → point_fee − Σ商品 point_fee，否则 0）", example = "0")
	public Integer point_freight_fee;

	@Schema(description = "商品总额（分；total_fee − (freight_fee − point_freight_fee)；**parity 字符串化**）", example = "90")
	public String item_total_fee;

	@Schema(description = "促销优惠合计（分；discount_info 中 type ∈ full_minus/full_discount/member_tag_targeted_promotion 的 discount_fee 之和）", example = "0")
	public Integer promotion_discount;

	@Schema(description = "商品新金额（分；total_fee − freight_fee + point_fee + coupon_discount + promotion_discount + member_discount）", example = "100")
	public Integer item_fee_new;

	/** APP 附加信息 9 键。证据：OrderAppAttachAdminBuilder.buildAppInfo（8 键，与 OrdersFapiaolistAppInfo 同源）+ AdminOrderDetailService:148-155 追加 delivery_log。 */
	@Schema(name = "OrdersOrderDetailAppInfo")
	public static class OrdersOrderDetailAppInfoDoc {

		@Schema(description = "状态信息（main_status/child_status）")
		public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistStatusInfoDoc status_info;

		@Schema(description = "列表状态文案", example = "已付款待发货")
		public String list_status_mag;

		@Schema(description = "详情状态（icon/main_msg/description/type）")
		public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistDetailStatusDoc detail_status;

		@Schema(description = "操作按钮数组（元素 type/name；DataPass 遮罩时剔除 contact）")
		public List<OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistButtonDoc> buttons;

		@Schema(description = "配送方式名：普通快递/同城快递/自提/自配", example = "普通快递")
		public String delivery_type_name;

		@Schema(description = "配送方式文案", example = "商家快递配送")
		public String delivery_type_msg;

		@Schema(description = "订单种类文案（普通订单/拼团订单/社区活动订单等；其余空串）", example = "普通订单")
		public String order_class_name;

		@Schema(description = "终止信息（取消/完成/未妥投时 {msg,time}；否则 null）")
		public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistTerminalInfoDoc terminal_info;

		@Schema(description = "物流时间线（app_info 非空时追加；元素恒 5 键，time 升序）")
		public List<OrdersOrderDetailDeliveryLogEntryDoc> delivery_log;
	}

	/** 时间线节点。证据：OrderDeliveryTimelineService.node:189-197 + buildDeliveryLog:54-125。 */
	@Schema(name = "OrdersOrderDetailDeliveryLogEntry")
	public static class OrdersOrderDetailDeliveryLogEntryDoc {

		@Schema(description = "节点时间（Unix 秒）", example = "1700000000")
		public Integer time;

		@Schema(description = "节点文案：买家已下单/买家已付款/商家已接单/同城配送日志/商家已发货/物流信息修改/收货人确认签收/未妥投/自配日志（解密）", example = "买家已下单")
		public String msg;

		@Schema(description = "层级：0 主节点 / 1 日志节点（dada 同城配送、merchant 自配）", example = "0")
		public Integer level;

		@Schema(description = "配送备注（merchant 自配日志取存储值；其余恒空串）", example = "")
		public String delivery_remark;

		@Schema(description = "图片数组（merchant 自配日志 pics JSON 解码；其余恒 []）", example = "[]")
		public List<Object> pics;
	}

	/** 导购员信息。证据：AdminOrderDetailSalespersonLookupPortImpl.loadSalespersonForOrderDetail:38-58。 */
	@Schema(name = "OrdersOrderDetailSalespersonInfo")
	public static class OrdersOrderDetailSalespersonInfoDoc {

		@Schema(description = "导购员 ID", example = "1")
		public Long salesperson_id;

		@Schema(description = "姓名（可 null）", example = "张三")
		public String name;

		@Schema(description = "手机号（可 null）", example = "13800000000")
		public String mobile;

		@Schema(description = "工号（可 null）", example = "")
		public String number;

		@Schema(description = "店铺名称（可 null）", example = "示例店铺")
		public String shop_name;
	}

	/** POS 经手账号。证据：PosStoreAccountQueryService.toOrderInfoRow:169-179（不含密码）。 */
	@Schema(name = "OrdersOrderDetailPosStoreAccountInfo")
	public static class OrdersOrderDetailPosStoreAccountInfoDoc {

		@Schema(description = "账号 ID", example = "1")
		public Long id;

		@Schema(description = "工号（null → 空串）", example = "")
		public String employee_no;

		@Schema(description = "姓名（null → 空串）", example = "张三")
		public String name;

		@Schema(description = "手机号（null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "角色（null → 空串）", example = "")
		public String role;

		@Schema(description = "店铺 ID（null → 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "状态：enabled/disabled/resigned（null → 空串）", example = "enabled")
		public String status;
	}
}
