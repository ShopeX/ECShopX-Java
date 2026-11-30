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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后详情 order_info 与 app_info.order_info（{@code NormalOrdersServiceOrderDataAssembler}
 * 126 键经 {@code AftersalesAdminDetailPhpParityApplier.normalizeOrderInfo}：移除
 * coupon_discount_desc/member_discount_desc/original_order_id，14 个 id 键转字符串，act_id 0→null，
 * third_params null→[]，fee_rate 整数归一，app_pay_type_desc 空/{}→「微信小程序」）。订单查无时为 {}。
 */
@Schema(name = "AftersalesDetailOrderInfo", description = "订单头信息（123 键，PHP 对齐后；查无订单为 {}）")
public class AftersalesDetailOrderInfoDoc {

	@Schema(description = "（字符串化，null→\"0\"）订单 id", example = "1001")
	public String order_id;

	@Schema(description = "订单标题", nullable = true)
	public String title;

	@Schema(description = "（字符串化，null→\"0\"）公司 id", example = "1")
	public String company_id;

	@Schema(description = "（字符串化，null→\"0\"）会员 id", example = "5")
	public String user_id;

	@Schema(description = "（0/null 归 null）活动 id", nullable = true)
	public Long act_id;

	@Schema(description = "手机号", nullable = true)
	public String mobile;

	@Schema(description = "佣金（分）", example = "0")
	public Integer commission_fee;

	@Schema(description = "运费（分；null → 0）", example = "0")
	public Integer freight_fee;

	@Schema(description = "运费积分", example = "0")
	public Integer freight_point;

	@Schema(description = "运费积分金额", example = "0")
	public Integer freight_point_fee;

	@Schema(description = "运费类型", example = "cash")
	public String freight_type;

	@Schema(description = "商品金额（字符串）", example = "100")
	public String item_fee;

	@Schema(description = "商品积分", example = "0")
	public Integer item_point;

	@Schema(description = "成本（分）", example = "0")
	public Integer cost_fee;

	@Schema(description = "总金额（字符串）", example = "100")
	public String total_fee;

	@Schema(description = "市场价（字符串）", nullable = true)
	public String market_fee;

	@Schema(description = "分阶段已付（分）", example = "0")
	public Integer step_paid_fee;

	@Schema(description = "返利合计", example = "0")
	public Integer total_rebate;

	@Schema(description = "（字符串化，null→\"0\"）店铺 id", example = "0")
	public String distributor_id;

	@Schema(description = "下单方", example = "self")
	public String order_holder;

	@Schema(description = "收货方式", example = "logistics")
	public String receipt_type;

	@Schema(description = "（字符串化，null→\"0\"）自提码", example = "0")
	public String ziti_code;

	@Schema(description = "（字符串化，null→\"0\"）门店 id", example = "0")
	public String shop_id;

	@Schema(description = "自提状态", example = "NOTZITI")
	public String ziti_status;

	@Schema(description = "订单状态", nullable = true)
	public String order_status;

	@Schema(description = "订单来源", example = "member")
	public String order_source;

	@Schema(description = "订单类型", example = "normal")
	public String order_type;

	@Schema(description = "订单分类", example = "normal")
	public String order_class;

	@Schema(description = "自动取消时间（字符串）", nullable = true)
	public String auto_cancel_time;

	@Schema(description = "距自动取消秒数（计算值）", example = "0")
	public Long auto_cancel_seconds;

	@Schema(description = "自动完成时间（字符串）", nullable = true)
	public String auto_finish_time;

	@Schema(description = "是否分销", example = "false")
	public Boolean is_distribution;

	@Schema(description = "来源 id", nullable = true)
	public Long source_id;

	@Schema(description = "监控 id", nullable = true)
	public Long monitor_id;

	@Schema(description = "（字符串化，null→\"0\"）导购 id", example = "0")
	public String salesman_id;

	@Schema(description = "POS 门店账号 id（null → 0）", example = "0")
	public Long pos_store_account_id;

	@Schema(description = "物流公司", nullable = true)
	public String delivery_corp;

	@Schema(description = "物流来源", nullable = true)
	public String delivery_corp_source;

	@Schema(description = "物流单号", nullable = true)
	public String delivery_code;

	@Schema(description = "物流凭证图", nullable = true)
	public String delivery_img;

	@Schema(description = "发货状态", example = "PENDING")
	public String delivery_status;

	@Schema(description = "取消状态", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "发货时间（Unix 秒）", nullable = true)
	public Integer delivery_time;

	@Schema(description = "完成时间（Unix 秒）", nullable = true)
	public Long end_time;

	@Schema(description = "完成时间格式化 yyyy-MM-dd HH:mm:ss（≤0 空串）", example = "")
	public String end_date;

	@Schema(description = "收货人", nullable = true)
	public String receiver_name;

	@Schema(description = "收货手机号", nullable = true)
	public String receiver_mobile;

	@Schema(description = "收货邮编", nullable = true)
	public String receiver_zip;

	@Schema(description = "收货省", nullable = true)
	public String receiver_state;

	@Schema(description = "收货市", nullable = true)
	public String receiver_city;

	@Schema(description = "收货区", nullable = true)
	public String receiver_district;

	@Schema(description = "收货地址", nullable = true)
	public String receiver_address;

	@Schema(description = "会员优惠（分；null → 0）", example = "0")
	public Integer member_discount;

	@Schema(description = "券优惠（分；null → 0）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠合计（分；库 0/null 时取会员+券优惠）", example = "0")
	public Integer discount_fee;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;

	@Schema(description = "币种", example = "CNY")
	public String fee_type;

	@Schema(description = "（整数值输出整数，否则小数）汇率", example = "1")
	public Object fee_rate;

	@Schema(description = "币种符号", example = "￥")
	public String fee_symbol;

	@Schema(description = "人民币金额（汇率×总额，分）", example = "100")
	public Integer cny_fee;

	@Schema(description = "积分", example = "0")
	public Integer point;

	@Schema(description = "支付方式", example = "")
	public String pay_type;

	@Schema(description = "支付渠道", nullable = true)
	public String pay_channel;

	@Schema(description = "买家备注", nullable = true)
	public String remark;

	@Schema(description = "店铺备注", example = "")
	public String distributor_remark;

	@Schema(description = "（null 时为 []；否则库值原样）第三方参数", nullable = true)
	public Object third_params;

	@Schema(description = "发票（空串归 null）", nullable = true)
	public String invoice;

	@Schema(description = "赠送积分", example = "0")
	public Integer send_point;

	@Schema(description = "是否评价", example = "false")
	public Boolean is_rate;

	@Schema(description = "是否开票", example = "false")
	public Boolean is_invoiced;

	@Schema(description = "发票号", nullable = true)
	public String invoice_number;

	@Schema(description = "审核状态", example = "processing")
	public String audit_status;

	@Schema(description = "审核文案", example = "正在审核订单")
	public String audit_msg;

	@Schema(description = "积分金额", example = "0")
	public Integer point_fee;

	@Schema(description = "积分抵扣", example = "0")
	public Integer point_use;

	@Schema(description = "上级积分抵扣", example = "0")
	public Integer uppoint_use;

	@Schema(description = "积分上级抵扣", example = "0")
	public Integer point_up_use;

	@Schema(description = "支付状态", example = "NOTPAY")
	public String pay_status;

	@Schema(description = "获得积分", example = "0")
	public Integer get_points;

	@Schema(description = "奖励积分", example = "0")
	public Integer bonus_points;

	@Schema(description = "获得积分类型", example = "0")
	public Integer get_point_type;

	@Schema(description = "包装", nullable = true)
	public String pack;

	@Schema(description = "是否门店屏", example = "false")
	public Boolean is_shopscreen;

	@Schema(description = "是否物流", example = "false")
	public Boolean is_logistics;

	@Schema(description = "是否分账", example = "1")
	public Integer is_profitsharing;

	@Schema(description = "分账状态", example = "1")
	public Integer profitsharing_status;

	@Schema(description = "自动关闭售后时间（Unix 秒）", example = "0")
	public Integer order_auto_close_aftersales_time;

	@Schema(description = "分账比例", nullable = true)
	public Integer profitsharing_rate;

	@Schema(description = "绑定授权码", nullable = true)
	public String bind_auth_code;

	@Schema(description = "额外积分", example = "0")
	public Integer extra_points;

	@Schema(description = "（字符串化，null→\"0\"）销售导购店铺 id", example = "0")
	public String sale_salesman_distributor_id;

	@Schema(description = "（字符串化，null→\"0\"）绑定导购 id", example = "0")
	public String bind_salesman_id;

	@Schema(description = "（字符串化，null→\"0\"）绑定导购店铺 id", example = "0")
	public String bind_salesman_distributor_id;

	@Schema(description = "会话 id", nullable = true)
	public String chat_id;

	@Schema(description = "是否消费", example = "0")
	public Integer is_consumption;

	@Schema(description = "app 支付类型", example = "07")
	public String app_pay_type;

	@Schema(description = "app 支付类型描述（JSON 字符串；空/\"{}\" 时固定「微信小程序」）", example = "微信小程序")
	public String app_pay_type_desc;

	@Schema(description = "（字符串化，null→\"0\"）商户 id", example = "0")
	public String merchant_id;

	@Schema(description = "（字符串化，null→\"0\"）街道父 id", example = "0")
	public String subdistrict_parent_id;

	@Schema(description = "（字符串化，null→\"0\"）街道 id", example = "0")
	public String subdistrict_id;

	@Schema(description = "楼栋号", example = "")
	public String building_number;

	@Schema(description = "门牌号", example = "")
	public String house_number;

	@Schema(description = "操作者 id", example = "0")
	public Integer operator_id;

	@Schema(description = "剩余可售后数量", example = "0")
	public Integer left_aftersales_num;

	@Schema(description = "来源", nullable = true)
	public String source_from;

	@Schema(description = "自配送状态", example = "NOTMERCHANT")
	public String self_delivery_status;

	@Schema(description = "（字符串化，null→\"0\"）自配送员 id", example = "0")
	public String self_delivery_operator_id;

	@Schema(description = "自配送费", example = "0")
	public Integer self_delivery_fee;

	@Schema(description = "自配送时间", example = "0")
	public Integer self_delivery_time;

	@Schema(description = "供应商 id", example = "0")
	public Integer supplier_id;

	@Schema(description = "自配送完成时间", nullable = true)
	public Long self_delivery_end_time;

	@Schema(description = "线下支付状态", example = "-1")
	public Integer offline_payment_status;

	@Schema(description = "处方状态", example = "0")
	public Integer prescription_status;

	@Schema(description = "发票状态", example = "PENDING")
	public String invoice_status;

	@Schema(description = "数云积分预 id", nullable = true)
	public String dm_point_preid;

	@Schema(description = "类型", example = "0")
	public Integer type;

	@Schema(description = "应税额", example = "0")
	public Integer taxable_fee;

	@Schema(description = "证件 id", nullable = true)
	public String identity_id;

	@Schema(description = "证件姓名", nullable = true)
	public String identity_name;

	@Schema(description = "总税", example = "0")
	public Integer total_tax;

	@Schema(description = "是否线上单（\"1\"/\"0\"）", example = "1")
	public String is_online_order;

	@Schema(
			description = "优惠明细数组（discount_info JSON 解析；或 coupon/member_discount_desc 加 type）；元素含 type 等键",
			example = "[]")
	public Object discount_info;
}
