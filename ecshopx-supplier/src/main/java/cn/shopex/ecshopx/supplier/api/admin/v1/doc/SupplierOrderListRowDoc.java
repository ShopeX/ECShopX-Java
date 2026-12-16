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
 * 仅 OpenAPI 文档；供应商订单列表行（SupplierOrderListRowMaps.toRow 71 键 + prescription_status/diagnosis_data/order_status_msg/items/
 * can_apply_cancel/distributor_name，**恒 77 键**）。dada 收货的达达状态覆盖在列表路径不生效（dadaData=null）。
 */
@Schema(name = "SupplierOrderListRow")
public class SupplierOrderListRowDoc {

	@Schema(description = "供应商订单ID", example = "501")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "平台订单ID", example = "7001")
	public Long order_id;

	@Schema(description = "订单标题", example = "示例商品 等2件")
	public String title;

	@Schema(description = "店铺ID", example = "1")
	public Long shop_id;

	@Schema(description = "成本金额（分）", example = "8000")
	public Integer cost_fee;

	@Schema(description = "佣金金额（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "会员用户ID", example = "2001")
	public Long user_id;

	@Schema(description = "活动ID")
	public Long act_id;

	@Schema(description = "会员手机号（库内原值）", example = "13800138000")
	public String mobile;

	@Schema(description = "订单类别（默认 normal）", example = "normal")
	public String order_class;

	@Schema(description = "运费（分）", example = "0")
	public Integer freight_fee;

	@Schema(description = "运费支付方式（默认 cash）", example = "cash")
	public String freight_type;

	@Schema(description = "货品金额（**字符串**原值）", example = "10000")
	public String item_fee;

	@Schema(description = "订单总额（**字符串**原值）", example = "9500")
	public String total_fee;

	@Schema(description = "市场价（字符串原值）", example = "12000")
	public String market_fee;

	@Schema(description = "分阶段已付（分）", example = "0")
	public Integer step_paid_fee;

	@Schema(description = "返利合计（分）", example = "0")
	public Integer total_rebate;

	@Schema(description = "店铺ID（0=平台自营）", example = "12")
	public Long distributor_id;

	@Schema(description = "收货方式（logistics/ziti/dada）", example = "logistics")
	public String receipt_type;

	@Schema(description = "自提码", example = "0")
	public Long ziti_code;

	@Schema(description = "自提状态（默认 NOTZITI）", example = "NOTZITI")
	public String ziti_status;

	@Schema(description = "订单状态（NOTPAY/PAYED/WAIT_PAID_CONFIRM/WAIT_BUYER_CONFIRM/DONE/CANCEL/REVIEW_PASS/REFUND_PROCESS/REFUND_SUCCESS/PART_PAYMENT/WAIT_GROUPS_SUCCESS 等）", example = "PAYED")
	public String order_status;

	@Schema(description = "支付状态（默认 NOTPAY）", example = "PAYED")
	public String pay_status;

	@Schema(description = "订单来源（默认 member）", example = "member")
	public String order_source;

	@Schema(description = "订单类型（默认 normal）", example = "normal")
	public String order_type;

	@Schema(description = "是否分销订单", example = "false")
	public Boolean is_distribution;

	@Schema(description = "来源ID")
	public Long source_id;

	@Schema(description = "物流公司")
	public String delivery_corp;

	@Schema(description = "物流公司来源")
	public String delivery_corp_source;

	@Schema(description = "物流单号")
	public String delivery_code;

	@Schema(description = "发货凭证图")
	public String delivery_img;

	@Schema(description = "发货时间（Unix 秒）")
	public Integer delivery_time;

	@Schema(description = "结束时间（Unix 秒）")
	public Long end_time;

	@Schema(description = "发货状态（PENDING/PARTAIL/DONE）", example = "PENDING")
	public String delivery_status;

	@Schema(description = "取消状态（NO_APPLY_CANCEL/WAIT_PROCESS/REFUND_PROCESS/SUCCESS/FAILS）", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "收货人", example = "张三")
	public String receiver_name;

	@Schema(description = "收货手机号（库内原值）", example = "13800138000")
	public String receiver_mobile;

	@Schema(description = "收货邮编")
	public String receiver_zip;

	@Schema(description = "省", example = "广东省")
	public String receiver_state;

	@Schema(description = "市", example = "深圳市")
	public String receiver_city;

	@Schema(description = "区", example = "南山区")
	public String receiver_district;

	@Schema(description = "详细地址", example = "科苑路 15 号")
	public String receiver_address;

	@Schema(description = "会员折扣（分）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券折扣（分）", example = "500")
	public Integer coupon_discount;

	@Schema(description = "折扣合计（分）", example = "500")
	public Integer discount_fee;

	@Schema(description = "折扣信息（JSON 字符串原值）")
	public String discount_info;

	@Schema(description = "优惠券折扣描述（默认空串）", example = "")
	public String coupon_discount_desc;

	@Schema(description = "会员折扣描述（默认空串）", example = "")
	public String member_discount_desc;

	@Schema(description = "币种（默认 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（默认 1.0）", example = "1.0")
	public Float fee_rate;

	@Schema(description = "币种符号（默认 ￥）", example = "￥")
	public String fee_symbol;

	@Schema(description = "单品积分", example = "0")
	public Integer item_point;

	@Schema(description = "积分", example = "0")
	public Integer point;

	@Schema(description = "支付方式（默认空串）", example = "wechat")
	public String pay_type;

	@Schema(description = "支付渠道（默认空串）", example = "wxapp")
	public String pay_channel;

	@Schema(description = "订单备注")
	public String remark;

	@Schema(description = "发票信息（JSON 字符串原值）")
	public String invoice;

	@Schema(description = "发票号（默认空串）", example = "")
	public String invoice_number;

	@Schema(description = "是否已开票", example = "false")
	public Boolean is_invoiced;

	@Schema(description = "赠送积分", example = "0")
	public Integer send_point;

	@Schema(description = "类型（默认 0；1=跨境）", example = "0")
	public Integer type;

	@Schema(description = "积分金额（分）", example = "0")
	public Integer point_fee;

	@Schema(description = "积分抵扣", example = "0")
	public Integer point_use;

	@Schema(description = "包装信息")
	public String pack;

	@Schema(description = "操作员ID", example = "0")
	public Integer operator_id;

	@Schema(description = "来源渠道")
	public String source_from;

	@Schema(description = "供应商ID（=JWT operator_id）", example = "5")
	public Integer supplier_id;

	@Schema(description = "是否已结算", example = "false")
	public Boolean is_settled;

	@Schema(description = "下单时间（Unix 秒）", example = "1764892800")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer update_time;

	@Schema(description = "处方状态（**恒 0**（putIfAbsent，本表无处方字段））", example = "0")
	public Integer prescription_status;

	@Schema(description = "问诊数据（**恒 null**（putIfAbsent））")
	public Object diagnosis_data;

	@Schema(description = "状态文案（等待成团/待支付/支付待确认/待自提/部分发货/待收货/待发货（ERP 开启为审核中）/部分出库/审核完成,待出库/已关闭/已取消/退款处理中/等待退款/已完成/已退款/部分付款/订单异常）", example = "待发货")
	public String order_status_msg;

	@Schema(description = "本供应商订单明细数组（元素恒 65 键+5 跨境条件键；无明细 []）")
	public java.util.List<SupplierOrderListItemDoc> items;

	@Schema(description = "是否可申请取消（0/1：NOTPAY/PAYED 且取消状态允许（repeat_cancel 设置或被拒取消可再申请；非 FAILS 的已申请状态置 0））", example = "1")
	public Integer can_apply_cancel;

	@Schema(description = "是否显示退定金：预售母单已取消/已退款，定金已付且未进入退款流程，并有可退现金或积分；仅为按钮展示标记", example = "true")
	public Boolean can_refund_deposit;

	@Schema(description = "店铺名称（当前公司 distributor 查询；0=平台自营名；查不到空串）", example = "城东门店")
	public String distributor_name;
}
