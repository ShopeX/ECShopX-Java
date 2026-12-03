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
 * 仅 OpenAPI 文档；发票列表行 orderInfo 订单详情树（AdminNormalOrderDetailService.buildOrderBundle:126-362 的 orderInfo，
 * checkaftersales=false、detailFrom=api）。基础 126 键（NormalOrdersServiceOrderDataAssembler.toServiceOrderData:51-200，
 * order_id/company_id 覆写）+ 27 追加键（部分条件）。
 * 行级三态（UserOrderInvoiceAdminGetInvoiceListService.resolveOrderInfoForRow:126-162）：
 * order_id 空白/非数字/assoc 查无 → **false**；buildOrderBundle 抛含「订单不存在」的 ResourceException 或 orderInfo 非 Map → **{}**；
 * 正常 → 本对象。其余 ResourceException 原样上抛（嵌入 422/500）。
 * items 行：itemToMap:38-125（70 键含 5 跨境条件键）+ buildOrderBundle 追加（item_holder/supplier_name/after_sales_fee/
 * remain_fee/remain_point/refundable_amount/delivery_item_num 归一/delivery_corp_name 条件）+ SKU applier（item_spec 条件/item_spec_desc 覆写）
 * + catalog applier（sale_price 条件/item_holder/supplier_name 覆写）。
 * app_info：OrderAppAttachAdminBuilder.buildAppInfo:51-308（8 键）。dada：dadaToMap:182-205（15 键或 {}）。
 * ziti_info：zitiToMap:511-526（12 键，仅 receipt_type=ziti 且行存在）。orders_purchase_info：
 * OrderDetailEmployeePurchaseEnrichmentPortImpl.enrich:36-71（10 键或 null；employee_purchase 类追加 4 键）。
 */
@Schema(name = "OrdersFapiaolistOrderInfo")
public class OrdersFapiaolistOrderInfoDoc {

	// ── 基础 126 键（toServiceOrderData；类型证据 NormalOrders 域）──

	@Schema(description = "订单号（**字符串**，覆写为 trim 后订单号）", example = "202311010001")
	public String order_id;

	@Schema(description = "订单标题（可 null）", example = "示例商品")
	public String title;

	@Schema(description = "公司 ID（覆写为 JWT company_id）", example = "1")
	public Long company_id;

	@Schema(description = "用户 ID（可 null）", example = "1")
	public Long user_id;

	@Schema(description = "营销活动 ID（可 null）", example = "0")
	public Long act_id;

	@Schema(description = "手机号（可 null）", example = "13800000000")
	public String mobile;

	@Schema(description = "佣金（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "运费（分；null 归一 0）", example = "0")
	public Integer freight_fee;

	@Schema(description = "运费使用的积分", example = "0")
	public Integer freight_point;

	@Schema(description = "运费积分抵扣金额（分）", example = "0")
	public Integer freight_point_fee;

	@Schema(description = "运费类型：cash 现金 / point 积分", example = "cash")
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

	@Schema(description = "分销商 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "订单归属：self/distributor/supplier/self_supplier", example = "self")
	public String order_holder;

	@Schema(description = "收货方式：logistics/ziti/dada/merchant", example = "logistics")
	public String receipt_type;

	@Schema(description = "店铺自提码", example = "0")
	public Long ziti_code;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "自提状态：PENDING/DONE/NOTZITI/APPROVE", example = "NOTZITI")
	public String ziti_status;

	@Schema(description = "订单状态：DONE/NOTPAY/PART_PAYMENT/WAIT_GROUPS_SUCCESS/PAYED/CANCEL/WAIT_BUYER_CONFIRM（NOTPAY 超时可能合成 CANCEL）", example = "PAYED")
	public String order_status;

	@Schema(description = "订单来源：member/shop/salesperson", example = "member")
	public String order_source;

	@Schema(description = "订单类型（normal 等）", example = "normal")
	public String order_type;

	@Schema(description = "订单种类：normal/groups/community/bargain/seckill/shopguide/pointsmall/excard", example = "normal")
	public String order_class;

	@Schema(description = "订单自动取消时间（字符串秒）", example = "0")
	public String auto_cancel_time;

	@Schema(description = "自动取消剩余秒（解析秒 − 当前秒，可为负）", example = "-1700000000")
	public Long auto_cancel_seconds;

	@Schema(description = "订单自动完成时间（字符串；可 null）", example = "0")
	public String auto_finish_time;

	@Schema(description = "是否分销订单", example = "false")
	public Boolean is_distribution;

	@Schema(description = "订单来源 ID（可 null）", example = "0")
	public Long source_id;

	@Schema(description = "订单监控页面 ID（可 null）", example = "0")
	public Long monitor_id;

	@Schema(description = "导购员 ID", example = "0")
	public Long salesman_id;

	@Schema(description = "POS 经手账号（null 归一 0）", example = "0")
	public Long pos_store_account_id;

	@Schema(description = "快递公司编码（可 null；delivery_type=new 且有发货单时覆写）", example = "SF")
	public String delivery_corp;

	@Schema(description = "快递代码来源（可 null）", example = "kuaidi100")
	public String delivery_corp_source;

	@Schema(description = "快递单号（可 null；delivery_type=new 且有发货单时覆写）", example = "SF1234567890")
	public String delivery_code;

	@Schema(description = "快递发货凭证（可 null）", example = "")
	public String delivery_img;

	@Schema(description = "发货状态：DONE/PENDING/PARTAIL", example = "PENDING")
	public String delivery_status;

	@Schema(description = "取消状态：NO_APPLY_CANCEL/WAIT_PROCESS/REFUND_PROCESS/SUCCESS/FAILS", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "发货时间（Unix 秒；可 null）", example = "1700000000")
	public Integer delivery_time;

	@Schema(description = "订单完成时间（Unix 秒；可 null）", example = "0")
	public Long end_time;

	@Schema(description = "完成时间格式化 yyyy-MM-dd HH:mm:ss（null/≤0 → 空串）", example = "")
	public String end_date;

	@Schema(description = "收货人姓名（可 null）", example = "张三")
	public String receiver_name;

	@Schema(description = "收货人手机号（可 null）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "收货人邮编（可 null）", example = "200000")
	public String receiver_zip;

	@Schema(description = "收货人省份（可 null）", example = "上海市")
	public String receiver_state;

	@Schema(description = "收货人城市（可 null）", example = "上海市")
	public String receiver_city;

	@Schema(description = "收货人地区（可 null）", example = "浦东新区")
	public String receiver_district;

	@Schema(description = "收货人详细地址（可 null）", example = "示例路 1 号")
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

	@Schema(description = "货币汇率（缺省 1）", example = "1.0")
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

	@Schema(description = "第三方特殊字段 JSON 字符串（可 null）", example = "")
	public String third_params;

	@Schema(description = "发票信息 JSON 字符串（空串归一 null）", example = "")
	public String invoice;

	@Schema(description = "是否分发积分：0 否 / 1 是", example = "0")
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

	@Schema(description = "销售导购店铺 ID", example = "0")
	public Long sale_salesman_distributor_id;

	@Schema(description = "绑定导购员 ID", example = "0")
	public Long bind_salesman_id;

	@Schema(description = "绑定导购店铺 ID", example = "0")
	public Long bind_salesman_distributor_id;

	@Schema(description = "客户群 ID（可 null）", example = "")
	public String chat_id;

	@Schema(description = "是否已处理增加消费金额：0 未 / 1 已", example = "0")
	public Integer is_consumption;

	@Schema(description = "支付类型 01-13（见域注释）", example = "07")
	public String app_pay_type;

	@Schema(description = "支付类型描述 JSON 字符串（无有效映射 → \"{}\"）", example = "{}")
	public String app_pay_type_desc;

	@Schema(description = "商户 ID", example = "0")
	public Long merchant_id;

	@Schema(description = "街道 ID", example = "0")
	public Long subdistrict_parent_id;

	@Schema(description = "社区 ID", example = "0")
	public Long subdistrict_id;

	@Schema(description = "楼栋号", example = "")
	public String building_number;

	@Schema(description = "门牌号", example = "")
	public String house_number;

	@Schema(description = "操作者 ID", example = "0")
	public Integer operator_id;

	@Schema(description = "剩余可申请售后的数量", example = "0")
	public Integer left_aftersales_num;

	@Schema(description = "订单来源端：pc/h5/wxapp/aliapp/unknow/dianwu（可 null）", example = "wxapp")
	public String source_from;

	@Schema(description = "自配送状态：CONFIRMING/RECEIVEORDER/PACKAGED/DELIVERING/DONE/NOTMERCHANT", example = "NOTMERCHANT")
	public String self_delivery_status;

	@Schema(description = "自配送员 ID", example = "0")
	public Long self_delivery_operator_id;

	@Schema(description = "自配送费用（integer）", example = "0")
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

	@Schema(description = "优惠券使用详情 JSON 字符串（null 归一空串）", example = "")
	public String coupon_discount_desc;

	@Schema(description = "会员折扣使用详情 JSON 字符串（null 归一空串）", example = "")
	public String member_discount_desc;

	@Schema(description = "是否线上订单（**\"1\"/\"0\" 字符串**；null 归一 \"1\"）", example = "1")
	public String is_online_order;

	@Schema(description = "拆单前原始订单号（可 null）", example = "0")
	public Long original_order_id;

	@Schema(
			description = "订单优惠详情数组（存储 JSON 透传，键名运行时决定；证实键 type/info/rule/discount_fee；降级路径恒追加 type；无 → []）",
			example = "[{\"type\":\"coupon_discount\",\"info\":\"满减\",\"rule\":\"满减\",\"discount_fee\":10}]")
	public List<Map<String, Object>> discount_info;

	// ── buildOrderBundle 追加 27 键 ──

	@Schema(description = "订单商品行数组（按行 ID 升序；行键见 OrdersFapiaolistItem；无商品 → []）")
	public List<OrdersFapiaolistItemDoc> items;

	@Schema(description = "可否申请取消：0/1（NOTPAY/PAYED → 1；取消中且非驳回/非 FAILS → 0；repeat_cancel 设置影响）", example = "1")
	public Integer can_apply_cancel;

	@Schema(description = "可否申请售后（本端点 checkaftersales=false 恒 0）", example = "0")
	public Integer can_apply_aftersales;

	@Schema(description = "已退运费（本端点 checkaftersales=false 恒 0）", example = "0")
	public Integer refund_freight;

	@Schema(description = "可退运费（分；本端点 = freight_fee）", example = "0")
	public Integer refund_freight_amount;

	@Schema(description = "达达同城配信息（receipt_type=dada 且行存在 → 15 键对象；否则 {}）")
	public OrdersFapiaolistDadaDoc dada;

	@Schema(description = "订单状态文案（按 order_status/receipt_type/dada_status 解析，如 已付款待发货/配送中/已完成）", example = "已付款待发货")
	public String order_status_msg;

	@Schema(description = "APP 展示附加信息（8 键：状态/按钮/配送方式文案等）")
	public OrdersFapiaolistAppInfoDoc app_info;

	@Schema(description = "快递公司名称（条件键：delivery_corp 非空时 = 编码值；delivery_type=new 有发货单时取发货单名称）", example = "SF")
	public String delivery_corp_name;

	@Schema(description = "最晚售后时间（本端点恒 0）", example = "0")
	public Integer latest_aftersale_time;

	@Schema(description = "预计获取积分（get_points + bonus_points）", example = "0")
	public Integer estimate_get_points;

	@Schema(description = "发货模式：new 无单号 / old 订单或商品行有单号", example = "new")
	public String delivery_type;

	@Schema(description = "发货单主键（条件键：delivery_type=new 且发货单存在；Long 或空串）", example = "1")
	public Object orders_delivery_id;

	@Schema(description = "是否整单发货（条件键：delivery_type=new 且发货单存在；package_type=batch）", example = "true")
	public Boolean is_all_delivery;

	@Schema(description = "自提点信息（条件键：receipt_type=ziti 且行存在；12 键）")
	public OrdersFapiaolistZitiDoc ziti_info;

	@Schema(description = "自配送员手机号（缺省空串）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配送员姓名（缺省空串）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "线下支付审核状态（条件键：pay_type=offline_pay；-1 → null，否则同 offline_payment_status）", example = "0")
	public Integer offline_pay_check_status;

	@Schema(description = "企业购信息（10 键对象或 null；无企业购关联行 → null）")
	public OrdersFapiaolistPurchaseDoc orders_purchase_info;

	@Schema(description = "企业购购买方式（条件键：企业购行存在；cash/prepaid_point；空白 → null）", example = "cash")
	public String purchase_mode;

	@Schema(description = "购买方式文案（条件键：企业购行存在；现金/预充点数/空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "企业购活动 ID（条件键：企业购行存在）", example = "0")
	public Long employee_purchase_activity_id;

	@Schema(description = "企业购活动名称（条件键：企业购行存在；null → 空串）", example = "")
	public String employee_purchase_activity_name;

	@Schema(description = "企业 ID（条件键：order_class=employee_purchase 且企业购行存在）", example = "0")
	public Long enterprise_id;

	@Schema(description = "活动 ID（条件键：order_class=employee_purchase 且企业购行存在）", example = "0")
	public Long activity_id;

	@Schema(description = "是否共享门店库存（条件键：order_class=employee_purchase 且企业购行存在）", example = "false")
	public Boolean if_share_store;

	@Schema(description = "关闭修改时间（条件键：order_class=employee_purchase 且企业购行存在；Unix 秒或 null）", example = "0")
	public Integer close_modify_time;

	/** 订单商品行。证据：itemToMap:38-125 + buildOrderBundle:163-189 + SKU/catalog applier。 */
	@Schema(name = "OrdersFapiaolistItem")
	public static class OrdersFapiaolistItemDoc {

		@Schema(description = "订单商品行 ID", example = "1")
		public Long id;

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "产品 ID", example = "1")
		public Long goods_id;

		@Schema(description = "商品 ID", example = "1")
		public Long item_id;

		@Schema(description = "商品编码（可 null）", example = "BN001")
		public String item_bn;

		@Schema(description = "商品 SPU 编码（可 null）", example = "SPU001")
		public String goods_bn;

		@Schema(description = "商品成本价（分）", example = "0")
		public Integer cost_fee;

		@Schema(description = "佣金（分）", example = "0")
		public Integer commission_fee;

		@Schema(description = "门店 ID（可 null）", example = "0")
		public Long shop_id;

		@Schema(description = "营销活动 ID（可 null）", example = "0")
		public Long act_id;

		@Schema(description = "是否总部库存（可 null）", example = "true")
		public Boolean is_total_store;

		@Schema(description = "分销商 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "商品名称（可 null）", example = "示例商品")
		public String item_name;

		@Schema(description = "计量单位（可 null）", example = "个")
		public String item_unit;

		@Schema(description = "商品图片（可 null）", example = "")
		public String pic;

		@Schema(description = "购买数量", example = "2")
		public Integer num;

		@Schema(description = "单价（分）", example = "50")
		public Integer price;

		@Schema(description = "成本价（分）", example = "0")
		public Integer cost_price;

		@Schema(description = "原价（分）", example = "0")
		public Integer market_price;

		@Schema(description = "行总金额（分）", example = "100")
		public Integer total_fee;

		@Schema(description = "单个分销金额（分）", example = "0")
		public Integer rebate;

		@Schema(description = "总分销金额（分）", example = "0")
		public Integer total_rebate;

		@Schema(description = "运费模板 ID", example = "0")
		public Integer templates_id;

		@Schema(description = "商品总金额（分）", example = "100")
		public Integer item_fee;

		@Schema(description = "会员折扣金额（分）", example = "0")
		public Integer member_discount;

		@Schema(description = "优惠券抵扣金额（分）", example = "0")
		public Integer coupon_discount;

		@Schema(description = "行优惠金额（分；0 归一 member+coupon）", example = "0")
		public Integer discount_fee;

		@Schema(description = "行优惠详情数组（存储 JSON 透传；证实键 type/info/rule/discount_fee；无 → []）", example = "[]")
		public List<Map<String, Object>> discount_info;

		@Schema(description = "商品附加信息 JSON 字符串（可 null）", example = "")
		public String add_service_info;

		@Schema(description = "商品类型：normal 正常 / gift 赠品 / plus_buy 加价购", example = "normal")
		public String order_item_type;

		@Schema(description = "优惠券使用详情 JSON 字符串", example = "")
		public String coupon_discount_desc;

		@Schema(description = "会员折扣使用详情 JSON 字符串", example = "")
		public String member_discount_desc;

		@Schema(description = "是否评价（可 null）", example = "false")
		public Boolean is_rate;

		@Schema(description = "自动关闭售后时间（Unix 秒；可 null）", example = "0")
		public Integer auto_close_aftersales_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "快递公司编码（可 null）", example = "SF")
		public String delivery_corp;

		@Schema(description = "快递单号（可 null）", example = "SF1234567890")
		public String delivery_code;

		@Schema(description = "发货凭证（可 null）", example = "")
		public String delivery_img;

		@Schema(description = "发货时间（Unix 秒；可 null）", example = "1700000000")
		public Integer delivery_time;

		@Schema(description = "发货状态：DONE/PENDING", example = "PENDING")
		public String delivery_status;

		@Schema(description = "售后状态：WAIT_SELLER_AGREE/WAIT_BUYER_RETURN_GOODS/WAIT_SELLER_CONFIRM_GOODS/SELLER_REFUSE_BUYER/SELLER_SEND_GOODS/REFUND_SUCCESS/REFUND_CLOSED/CLOSED（可 null）", example = "")
		public String aftersales_status;

		@Schema(description = "退款金额（分）", example = "0")
		public Integer refunded_fee;

		@Schema(description = "货币类型", example = "CNY")
		public String fee_type;

		@Schema(description = "货币汇率", example = "1.0")
		public Float fee_rate;

		@Schema(description = "货币符号", example = "￥")
		public String fee_symbol;

		@Schema(description = "人民币金额（分；round(fee_rate×total_fee)）", example = "100")
		public Integer cny_fee;

		@Schema(description = "商品积分", example = "0")
		public Integer item_point;

		@Schema(description = "商品总积分", example = "0")
		public Integer point;

		@Schema(description = "规格描述（存储值；有真实 SKU 规格时覆写为 spec_name:spec_value_name 逗号拼接）", example = "颜色:红")
		public String item_spec_desc;

		@Schema(description = "体积", example = "0")
		public Integer volume;

		@Schema(description = "重量", example = "0.0")
		public Float weight;

		@Schema(description = "订单类型：0 普通 / 1 跨境", example = "0")
		public Integer type;

		@Schema(description = "商品税率（条件键：type=1 跨境；可 null）", example = "0.13")
		public String tax_rate;

		@Schema(description = "跨境税费（条件键：type=1）", example = "0")
		public Integer cross_border_tax;

		@Schema(description = "产地国名称（条件键：type=1；可 null）", example = "")
		public String origincountry_name;

		@Schema(description = "产地国国旗（条件键：type=1；可 null）", example = "")
		public String origincountry_img_url;

		@Schema(description = "计税总价（分；条件键：type=1）", example = "0")
		public Integer taxable_fee;

		@Schema(description = "积分抵扣分摊金额（分）", example = "0")
		public Integer point_fee;

		@Schema(description = "门店缺货总部快递发货", example = "false")
		public Boolean is_logistics;

		@Schema(description = "积分抵扣分摊积分值", example = "0")
		public Integer share_points;

		@Schema(description = "积分抵扣分摊升值数", example = "0")
		public Integer up_share_points;

		@Schema(description = "已发货数量（归一：DONE 且空 → num；min(值, num)）", example = "0")
		public Integer delivery_item_num;

		@Schema(description = "取消数量（可 null）", example = "0")
		public Integer cancel_item_num;

		@Schema(description = "商品获取积分", example = "0")
		public Integer get_points;

		@Schema(description = "供应商 ID", example = "0")
		public Integer supplier_id;

		@Schema(description = "是否处方药：0 否 / 1 是", example = "0")
		public Integer is_prescription;

		@Schema(description = "开票状态：0 否 / 1 已开票 / 2 开票中 / 3 红冲", example = "0")
		public Integer is_invoice;

		@Schema(description = "商品归属：self 自营 / supplier 供应商 / distributor 分销（catalog applier 按商品目录覆写）", example = "self")
		public String item_holder;

		@Schema(description = "供应商名称（item_holder=supplier 且查得名称时非空，否则空串）", example = "")
		public String supplier_name;

		@Schema(description = "售后金额（本端点恒 0）", example = "0")
		public Integer after_sales_fee;

		@Schema(description = "剩余金额（分；= total_fee）", example = "100")
		public Integer remain_fee;

		@Schema(description = "剩余积分（= point_fee）", example = "0")
		public Integer remain_point;

		@Schema(description = "可退金额（分；total_fee − refunded_fee）", example = "100")
		public Integer refundable_amount;

		@Schema(description = "快递公司名称（条件键：行 delivery_corp 非空时 = 编码值）", example = "SF")
		public String delivery_corp_name;

		@Schema(description = "真实 SKU 规格数组（条件键：商品有 item_spec 关联；元素 8 键）")
		public List<OrdersFapiaolistItemSpecDoc> item_spec;

		@Schema(description = "目录销售价（条件键：商品目录存在且 price 非 null；**字符串**）", example = "50")
		public String sale_price;
	}

	/** SKU 规格元素。证据：ItemsRelAttrValuesQueryService.assemble:143-152。 */
	@Schema(name = "OrdersFapiaolistItemSpec")
	public static class OrdersFapiaolistItemSpecDoc {

		@Schema(description = "商品 ID", example = "1")
		public Long item_id;

		@Schema(description = "规格 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "1")
		public Long spec_value_id;

		@Schema(description = "规格名（属性定义缺失 → \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（无 → null）", example = "")
		public String spec_custom_value_name;

		@Schema(description = "规格值显示名（自定义优先）", example = "红")
		public String spec_value_name;

		@Schema(description = "商品规格图列表（字符串数组）", example = "[]")
		public List<String> item_image_url;

		@Schema(description = "规格图（关联首图优先，否则规格值图；无 → 空串）", example = "")
		public String spec_image_url;
	}

	/** 达达信息。证据：dadaToMap:182-205；类型见 NormalOrdersRelDada 域。 */
	@Schema(name = "OrdersFapiaolistDada")
	public static class OrdersFapiaolistDadaDoc {

		@Schema(description = "关联行 ID", example = "1")
		public Long id;

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "达达状态（**字符串**；条件键：非 null 时存在）", example = "1")
		public String dada_status;

		@Schema(description = "达达运单号（可 null）", example = "")
		public String dada_delivery_no;

		@Schema(description = "达达取消来源（可 null）", example = "0")
		public Integer dada_cancel_from;

		@Schema(description = "配送员 ID（可 null）", example = "0")
		public Integer dm_id;

		@Schema(description = "配送员姓名（可 null）", example = "")
		public String dm_name;

		@Schema(description = "配送员手机号（可 null）", example = "")
		public String dm_mobile;

		@Schema(description = "取货时间（Unix 秒；可 null）", example = "0")
		public Integer pickup_time;

		@Schema(description = "接单时间（Unix 秒；可 null）", example = "0")
		public Integer accept_time;

		@Schema(description = "送达时间（Unix 秒；可 null）", example = "0")
		public Integer delivered_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "配送距离（恒 0）", example = "0")
		public Integer delivery_length;
	}

	/** 自提点信息。证据：zitiToMap:511-526。 */
	@Schema(name = "OrdersFapiaolistZiti")
	public static class OrdersFapiaolistZitiDoc {

		@Schema(description = "自提点名称", example = "示例门店")
		public String name;

		@Schema(description = "经度", example = "121.47")
		public String lng;

		@Schema(description = "纬度", example = "31.23")
		public String lat;

		@Schema(description = "省", example = "上海市")
		public String province;

		@Schema(description = "市", example = "上海市")
		public String city;

		@Schema(description = "区", example = "浦东新区")
		public String area;

		@Schema(description = "详细地址", example = "示例路 1 号")
		public String address;

		@Schema(description = "联系电话", example = "13800000000")
		public String contract_phone;

		@Schema(description = "自提日期", example = "2023-11-15")
		public String pickup_date;

		@Schema(description = "自提时段（存储 JSON 解码数组；空白/解码失败 → null）", example = "[]")
		public List<Object> pickup_time;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer update_time;
	}

	/** APP 附加信息。证据：buildAppInfo:298-307。 */
	@Schema(name = "OrdersFapiaolistAppInfo")
	public static class OrdersFapiaolistAppInfoDoc {

		@Schema(description = "状态信息（main_status：notpay/notship/shipping/finish/cancel；child_status：cancel_buyer/cancel_shop/dada_{status} 等）")
		public OrdersFapiaolistStatusInfoDoc status_info;

		@Schema(description = "列表状态文案（如 待付款/已付款待发货/配送中/已完成/订单已取消）", example = "已付款待发货")
		public String list_status_mag;

		@Schema(description = "详情状态（icon/main_msg/description/type）")
		public OrdersFapiaolistDetailStatusDoc detail_status;

		@Schema(description = "操作按钮数组（元素 type/name；按状态/收货方式/权限动态组合）")
		public List<OrdersFapiaolistButtonDoc> buttons;

		@Schema(description = "配送方式名：普通快递/同城快递/自提/自配", example = "普通快递")
		public String delivery_type_name;

		@Schema(description = "配送方式文案：商家快递配送/商家同城配送/门店自提/商家自配", example = "商家快递配送")
		public String delivery_type_msg;

		@Schema(description = "订单种类文案：普通订单/拼团订单/社区活动订单/助力订单/秒杀订单/导购订单/积分商城/兑换券订单（其余空串）", example = "普通订单")
		public String order_class_name;

		@Schema(description = "终止信息（条件：取消/完成/未妥投时 {msg,time}；否则 null）")
		public OrdersFapiaolistTerminalInfoDoc terminal_info;
	}

	@Schema(name = "OrdersFapiaolistStatusInfo")
	public static class OrdersFapiaolistStatusInfoDoc {

		@Schema(description = "主状态：notpay/notship/shipping/finish/cancel（缺省空串）", example = "notship")
		public String main_status;

		@Schema(description = "子状态：cancel_buyer/cancel_shop/dada_{status}（缺省空串）", example = "")
		public String child_status;
	}

	@Schema(name = "OrdersFapiaolistDetailStatus")
	public static class OrdersFapiaolistDetailStatusDoc {

		@Schema(description = "图标标识：success_1/success_2/delivery_1/delivery_2/payed_1..6/not_pay/cancel", example = "payed_1")
		public String icon;

		@Schema(description = "详情主文案（如 订单已付款，待发货）", example = "订单已付款，待发货")
		public String main_msg;

		@Schema(description = "描述文案（如 买家已支付，请尽快发货）", example = "买家已支付，请尽快发货")
		public String description;

		@Schema(description = "类型：text/not_pay/cancel/dada_cancel", example = "text")
		public String type;
	}

	@Schema(name = "OrdersFapiaolistButton")
	public static class OrdersFapiaolistButtonDoc {

		@Schema(description = "按钮类型：cancel/contact/payment/markdown/accept/consume/delivery/delivery2/confirmdeliverystaff/confirmpackag/canceldeliverystaff/updatedelivery/confirmcancel/aftersales 等", example = "delivery")
		public String type;

		@Schema(description = "按钮名称（BUTTON_DEFS 固定映射，如 取消订单/联系客户/发货）", example = "发货")
		public String name;
	}

	@Schema(name = "OrdersFapiaolistTerminalInfo")
	public static class OrdersFapiaolistTerminalInfoDoc {

		@Schema(description = "终止文案：取消时间/完成时间/未妥投时间", example = "完成时间")
		public String msg;

		@Schema(description = "终止时间（取 update_time/end_time）", example = "1700000000")
		public Object time;
	}

	/** 企业购信息。证据：OrderDetailEmployeePurchaseEnrichmentPortImpl.enrich:44-55。 */
	@Schema(name = "OrdersFapiaolistPurchase")
	public static class OrdersFapiaolistPurchaseDoc {

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "企业 ID", example = "1")
		public Long enterprise_id;

		@Schema(description = "活动 ID", example = "1")
		public Long activity_id;

		@Schema(description = "企业名称（可 null）", example = "示例企业")
		public String enterprise_name;

		@Schema(description = "类型（null → 空串）", example = "")
		public String type;

		@Schema(description = "员工姓名（可 null）", example = "张三")
		public String employee_name;

		@Schema(description = "购买方式：cash/prepaid_point（null → 空串）", example = "cash")
		public String purchase_mode;

		@Schema(description = "购买方式文案：现金/预充点数/空串", example = "现金")
		public String purchase_mode_desc;

		@Schema(description = "活动名称（可 null）", example = "示例活动")
		public String activity_name;
	}
}