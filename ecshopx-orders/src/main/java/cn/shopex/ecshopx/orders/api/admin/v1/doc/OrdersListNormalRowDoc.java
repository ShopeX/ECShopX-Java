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

/**
 * 仅 OpenAPI 文档；订单列表 normal 族行（kind=NORMAL、各 normal_ 前缀种类与 MEMBERCARD，AdminOrderListQueryExecutor.queryNormalOrdersPage:108-137）。
 * 基础 126 键与 {@link OrdersFapiaolistOrderInfoDoc} 同源（toServiceOrderData:51-200），差异：order_id 覆写 String、
 * company_id 覆写 Long（无 parity 字符串化）。decorateBatch（AdminNormalOrderListRowDecorator:109-252）追加 ~30 键
 * （items/cancelData/can_apply_cancel/can_apply_aftersales/dada/app_info〔经 StatusAppApplier〕/trade〔snake 50 键〕/delivery_type 族〔**无发货单时
 * orders_delivery_id/is_all_delivery 兜底空串**〕/ziti_info/offline_pay_check_status/latest_aftersale_time/
 * prescription_data/diagnosis_data/subdistrict 标签/pos_store_account_info/企业购 4 条件键）+ user_delete。
 * postProcessor（order_type 非空路径）再追加 salesman_info/salesman_mobile/salesman_name/salesman_user_id/
 * distributor_info/distributor_name/username/source_name/item_holder/supplier_name/promoter_user_id/data_masking 条件键。
 */
@Schema(name = "OrdersListNormalRow", description = "normal 族订单行（基础 126 + decorate ~30 + post 追加；条件键逐一标注）")
public class OrdersListNormalRowDoc {

	// ── 基础 126 键（toServiceOrderData；order_id/company_id 覆写）──

	@Schema(description = "订单号（**字符串**覆写）", example = "202311010001")
	public String order_id;

	@Schema(description = "订单标题（可 null）", example = "示例商品")
	public String title;

	@Schema(description = "公司 ID（Long 覆写）", example = "1")
	public Long company_id;

	@Schema(description = "用户 ID（可 null）", example = "1")
	public Long user_id;

	@Schema(description = "营销活动 ID（可 null）", example = "0")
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

	@Schema(description = "订单状态（NOTPAY 超时合成 CANCEL，drug 类除外）", example = "PAYED")
	public String order_status;

	@Schema(description = "订单来源：member/shop/salesperson", example = "member")
	public String order_source;

	@Schema(description = "订单类型（normal/membercard）", example = "normal")
	public String order_type;

	@Schema(description = "订单种类：normal/groups/community/bargain/seckill/shopguide/pointsmall/excard/drug/shopadmin/employee_purchase", example = "normal")
	public String order_class;

	@Schema(description = "自动取消时间（字符串秒）", example = "0")
	public String auto_cancel_time;

	@Schema(description = "自动取消剩余秒（可为负）", example = "1800")
	public Long auto_cancel_seconds;

	@Schema(description = "自动完成时间（字符串；可 null）", example = "0")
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

	@Schema(description = "快递公司编码（delivery_type=new 时覆写：有发货单取值，无发货单空串）", example = "SF")
	public String delivery_corp;

	@Schema(description = "快递代码来源（可 null）", example = "kuaidi100")
	public String delivery_corp_source;

	@Schema(description = "快递单号（delivery_type=new 时覆写，无发货单空串）", example = "SF1234567890")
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

	@Schema(description = "销售导购店铺 ID", example = "0")
	public Long sale_salesman_distributor_id;

	@Schema(description = "绑定导购员 ID", example = "0")
	public Long bind_salesman_id;

	@Schema(description = "绑定导购店铺 ID", example = "0")
	public Long bind_salesman_distributor_id;

	@Schema(description = "客户群 ID（可 null）", example = "")
	public String chat_id;

	@Schema(description = "是否已处理增加消费金额：0/1", example = "0")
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

	@Schema(description = "优惠券使用详情 JSON 字符串（null 归一空串）", example = "")
	public String coupon_discount_desc;

	@Schema(description = "会员折扣使用详情 JSON 字符串（null 归一空串）", example = "")
	public String member_discount_desc;

	@Schema(description = "是否线上订单（**\"1\"/\"0\" 字符串**；null 归一 \"1\"）", example = "1")
	public String is_online_order;

	@Schema(description = "拆单前原始订单号（可 null）", example = "0")
	public Long original_order_id;

	@Schema(
			description = "订单优惠详情数组（存储 JSON 透传；证实键 type/info/rule/discount_fee；无 → []）",
			example = "[{\"type\":\"coupon_discount\",\"info\":\"满减\",\"rule\":\"满减\",\"discount_fee\":10}]")
	public List<java.util.Map<String, Object>> discount_info;

	// ── decorateBatch 追加键 ──

	@Schema(description = "订单商品行数组（行 ID 升序；行键与 OrdersFapiaolistItem 同源 + sale_price=price；无 SKU/目录 applier）")
	public List<OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistItemDoc> items;

	@Schema(description = "可否申请取消：0/1（NOTPAY/PAYED → 1；取消中且非驳回/非 FAILS → 0；repeat_cancel 设置影响）", example = "1")
	public Integer can_apply_cancel;

	@Schema(description = "可否申请售后：0/1（left_aftersales_num>0 且未超时关闭 → 1；order_status=CANCEL → 0）", example = "1")
	public Integer can_apply_aftersales;

	@Schema(description = "已退运费（列表恒 0）", example = "0")
	public Integer refund_freight;

	@Schema(description = "可退运费（分；= freight_fee）", example = "0")
	public Integer refund_freight_amount;

	@Schema(description = "取消单信息（cancel_status≠NO_APPLY_CANCEL 且行存在 → 9 键对象；否则 {}）")
	public OrdersListCancelDataDoc cancelData;

	@Schema(description = "达达同城配信息（receipt_type=dada 且行存在 → 15 键；否则 {}；结构同 OrdersFapiaolistDada）")
	public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistDadaDoc dada;

	@Schema(description = "订单状态文案（StatusAppApplier 解析）", example = "已付款待发货")
	public String order_status_msg;

	@Schema(description = "APP 展示附加信息（8 键，结构同 OrdersFapiaolistAppInfo；buttons 首位恒插入 {type:remark,name:备注}；遮罩时剔除 contact）")
	public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistAppInfoDoc app_info;

	@Schema(description = "快递公司名称（条件键：delivery_corp 非空 = 编码值；delivery_type=new 有发货单取发货单名称，无发货单空串）", example = "SF")
	public String delivery_corp_name;

	@Schema(description = "预计获取积分（get_points + bonus_points）", example = "0")
	public Integer estimate_get_points;

	@Schema(description = "发货模式：new 无单号 / old 订单或商品行有单号", example = "new")
	public String delivery_type;

	@Schema(description = "发货单主键（delivery_type=new：有发货单 Long 或空串；**无发货单恒空串**）", example = "1")
	public Object orders_delivery_id;

	@Schema(description = "是否整单发货（delivery_type=new：有发货单 Boolean〔package_type=batch〕；**无发货单恒空串**）", example = "true")
	public Object is_all_delivery;

	@Schema(description = "自提点信息（条件键：receipt_type=ziti 且行存在；12 键，结构同 OrdersFapiaolistZiti）")
	public OrdersFapiaolistOrderInfoDoc.OrdersFapiaolistZitiDoc ziti_info;

	@Schema(description = "自配送员手机号（缺省空串）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配送员姓名（缺省空串）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "线下支付审核状态（-1 → null，否则同 offline_payment_status；列表恒追加）", example = "0")
	public Integer offline_pay_check_status;

	@Schema(description = "最晚售后时间（列表恒 0）", example = "0")
	public Integer latest_aftersale_time;

	@Schema(description = "最新交易行（**snake_case 50 键**，time_start 升序首条；无交易 {}；见 OrdersListTradeRow）")
	public OrdersListTradeRowDoc trade;

	@Schema(description = "处方单（prescription_status>0 且查得 → 37 键对象；否则 **[]**；见 OrdersListPrescriptionRow）")
	public OrdersListPrescriptionRowDoc prescription_data;

	@Schema(description = "问诊单（prescription_status>0 且查得 → 30 键对象；否则 **[]**；见 OrdersListDiagnosisRow）")
	public OrdersListDiagnosisRowDoc diagnosis_data;

	@Schema(description = "街道父级标签（subdistrict_parent_id>0 查 label；否则空串）", example = "示例街道")
	public String subdistrict_parent;

	@Schema(description = "街道标签（subdistrict_id>0 查 label；否则空串）", example = "示例居委")
	public String subdistrict;

	@Schema(description = "POS 经手账号信息（pos_store_account_id>0 且查得 → 7 键对象；否则 {}；结构同 OrdersOrderDetailPosStoreAccountInfo）")
	public OrdersOrderDetailOrderInfoDoc.OrdersOrderDetailPosStoreAccountInfoDoc pos_store_account_info;

	@Schema(description = "企业购购买方式（条件键：企业购信息存在；cash/prepaid_point；空 → null）", example = "cash")
	public String purchase_mode;

	@Schema(description = "购买方式文案（条件键：现金/预充点数/空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "企业购活动 ID（条件键）", example = "0")
	public Long employee_purchase_activity_id;

	@Schema(description = "企业购活动名称（条件键；null → 空串）", example = "")
	public String employee_purchase_activity_name;

	@Schema(description = "会员是否已注销（members_delete_record 命中 → true）", example = "false")
	public Boolean user_delete;

	// ── postProcessor 追加键（order_type 非空路径 + 通用）──

	@Schema(description = "推广员用户 ID（条件键：assoc.promoter_user_id>0 时覆写/追加）", example = "1")
	public Long promoter_user_id;

	@Schema(description = "导购员信息数组（恒 1 元素或 []；元素 33 键，见 OrdersListSalesmanInfoRow；遮罩时 name/mobile/salesman_name 脱敏）")
	public List<OrdersListSalesmanInfoRowDoc> salesman_info;

	@Schema(description = "导购员手机号（条件键：首轮 mirror 命中时追加）", example = "13800000000")
	public String salesman_mobile;

	@Schema(description = "导购员姓名（条件键：首轮 mirror 命中时追加）", example = "张三")
	public String salesman_name;

	@Schema(description = "导购员用户 ID（条件键：首轮 mirror 命中时追加）", example = "1")
	public Object salesman_user_id;

	@Schema(description = "店铺信息（distributor_id>0 → simple 73 键行〔查无 → []〕；≤0 → 自营占位；结构同 OrdersOrderDetailDistributorInfo 子集）")
	public OrdersOrderDetailDistributorInfoDoc distributor_info;

	@Schema(description = "店铺名称（distributor_info.name；无信息 → 空串）", example = "示例店铺")
	public String distributor_name;

	@Schema(description = "会员用户名（条件键：user_id>0 且联系人查得；遮罩时脱敏）", example = "user1")
	public String username;

	@Schema(description = "来源名称（条件键：source_id>0 且查得）", example = "示例来源")
	public String source_name;

	@Schema(description = "商品名拼接（条件键：items 有名称时逗号拼接）", example = "示例商品")
	public String item_holder;

	@Schema(description = "供应商名拼接（条件键：items.supplier_id>0 且查得名称时逗号拼接）", example = "示例供应商")
	public String supplier_name;

	@Schema(description = "DataPass 遮罩标记（条件键：datapass_block≠0 时恒 true）", example = "true")
	public Boolean data_masking;

	@Schema(description = "操作员描述（条件键：写入方存在时；遮罩时 mobile:name 分段脱敏）", example = "13800000000 : 张三")
	public String operator_desc;

	/** 取消单信息。证据：AdminNormalOrderListRowDecorator.cancelToMap:459-471。 */
	@Schema(name = "OrdersListCancelData")
	public static class OrdersListCancelDataDoc {

		@Schema(description = "取消单号（字符串）", example = "20231101000101")
		public String cancel_id;

		@Schema(description = "订单号（字符串）", example = "202311010001")
		public String order_id;

		@Schema(description = "公司 ID（字符串）", example = "1")
		public String company_id;

		@Schema(description = "取消来源（字符串）", example = "buyer")
		public String cancel_from;

		@Schema(description = "取消原因", example = "不想要了")
		public String cancel_reason;

		@Schema(description = "退款状态", example = "0")
		public Object refund_status;

		@Schema(description = "处理进度", example = "0")
		public Object progress;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer update_time;
	}
}