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
 * 仅 OpenAPI 文档；确认送达成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.confirmReceipt:792-794）。data 恒 126 键：
 * {@code NormalOrdersServiceOrderDataAssembler.toServiceOrderData(fresh)}（:51-200，126 键）+
 * 服务覆写 order_id（trim 后入参字符串）/company_id（JWT long）（AdminNormalOrderConfirmReceiptService:176-179）。
 * 确认后 order_status=DONE、end_time=本次确认秒、order_auto_close_aftersales_time=now+latest_aftersale_time 天。
 * 字段类型证据：NormalOrders 域（orders_normal_orders）。
 * 副作用（事务内）：UPDATE orders_normal_orders（WAIT_BUYER_CONFIRM→DONE）/order_associations/条件 supplier_order/条件 items 售后关闭时间；
 * （提交后）供应商同步 + 订单流程日志 publish + 条件银商分账 + 条件赠积分 + 分销佣金结算 + 分账计划关闭时间写入。
 * @Activated(routeAlias="order.confirmReceipt")。
 */
@Schema(name = "OrdersConfirmReceiptSuccessEnvelope")
public class OrdersConfirmReceiptSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "确认送达后的订单视图（恒 126 键）")
	public OrdersConfirmReceiptDataDoc data;

	/** 订单视图 126 键。证据：toServiceOrderData:53-199 + 服务覆写 :177-178；类型见 NormalOrders 域。 */
	@Schema(name = "OrdersConfirmReceiptData")
	public static class OrdersConfirmReceiptDataDoc {

		@Schema(description = "订单号（**字符串**，服务覆写为 trim 后入参）", example = "202311010001")
		public String order_id;

		@Schema(description = "订单标题（可 null）", example = "示例商品")
		public String title;

		@Schema(description = "公司 ID（服务覆写为 JWT company_id）", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "营销活动 ID（团购/社区拼团/秒杀等；可 null）", example = "0")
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

		@Schema(description = "运费类型（积分商城用）：cash 现金 / point 积分", example = "cash")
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

		@Schema(description = "订单归属：self 自营 / distributor 商家 / supplier 供应商 / self_supplier", example = "self")
		public String order_holder;

		@Schema(description = "收货方式：logistics / ziti / dada / merchant（本端点前置校验恒 merchant）", example = "merchant")
		public String receipt_type;

		@Schema(description = "店铺自提码", example = "0")
		public Long ziti_code;

		@Schema(description = "门店 ID", example = "0")
		public Long shop_id;

		@Schema(description = "自提状态：PENDING / DONE / NOTZITI / APPROVE", example = "NOTZITI")
		public String ziti_status;

		@Schema(description = "订单状态（确认后恒 DONE；枚举 DONE/NOTPAY/PART_PAYMENT/WAIT_GROUPS_SUCCESS/PAYED/CANCEL/WAIT_BUYER_CONFIRM）", example = "DONE")
		public String order_status;

		@Schema(description = "订单来源：member 用户自主 / shop 商家代客 / salesperson 业务员导购", example = "member")
		public String order_source;

		@Schema(description = "订单类型（本端点恒 normal）", example = "normal")
		public String order_type;

		@Schema(description = "订单种类：normal/groups/community/bargain/seckill/shopguide/pointsmall/excard", example = "normal")
		public String order_class;

		@Schema(description = "订单自动取消时间（字符串秒）", example = "0")
		public String auto_cancel_time;

		@Schema(description = "自动取消剩余秒（auto_cancel_time 解析秒 − 当前秒；不可解析按 0，可为负）", example = "-1700000000")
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

		@Schema(description = "POS 经手账号（null 归一 0；0=未绑定）", example = "0")
		public Long pos_store_account_id;

		@Schema(description = "快递公司（可 null）", example = "顺丰")
		public String delivery_corp;

		@Schema(description = "快递代码来源（可 null）", example = "kuaidi100")
		public String delivery_corp_source;

		@Schema(description = "快递单号（可 null）", example = "SF1234567890")
		public String delivery_code;

		@Schema(description = "快递发货凭证（可 null）", example = "")
		public String delivery_img;

		@Schema(description = "发货状态：DONE / PENDING / PARTAIL（本端点前置校验恒 DONE）", example = "DONE")
		public String delivery_status;

		@Schema(description = "取消状态：NO_APPLY_CANCEL / WAIT_PROCESS / REFUND_PROCESS / SUCCESS / FAILS", example = "NO_APPLY_CANCEL")
		public String cancel_status;

		@Schema(description = "发货时间（Unix 秒；可 null）", example = "1700000000")
		public Integer delivery_time;

		@Schema(description = "订单完成时间（Unix 秒；本次确认写入；可 null）", example = "1700000000")
		public Long end_time;

		@Schema(description = "完成时间格式化 yyyy-MM-dd HH:mm:ss（end_time null/≤0 → 空串；毫秒自动除 1000）", example = "2023-11-14 22:13:20")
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

		@Schema(description = "订单优惠金额（分；discount_fee null/0 时归一 member_discount+coupon_discount）", example = "10")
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

		@Schema(description = "人民币金额（分；round(fee_rate×total_fee)，total_fee 不可解析按 0）", example = "90")
		public Integer cny_fee;

		@Schema(description = "消费积分", example = "0")
		public Integer point;

		@Schema(description = "支付方式（如 chinaums 触发提交后银商分账）", example = "wechat")
		public String pay_type;

		@Schema(description = "adapay 支付渠道（可 null）", example = "wx_pub")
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

		@Schema(description = "跨境订单审核状态：approved / processing / rejected", example = "processing")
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

		@Schema(description = "支付状态：NOTPAY / PAYED / ADVANCE_PAY / TAIL_PAY", example = "PAYED")
		public String pay_status;

		@Schema(description = "订单获取积分", example = "0")
		public Integer get_points;

		@Schema(description = "购物赠送积分（>0 且 user_id>0 时提交后发放）", example = "0")
		public Integer bonus_points;

		@Schema(description = "获取积分类型：0 订单完成时送 / 1 下单时计算送", example = "0")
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

		@Schema(description = "自动关闭售后时间（Unix 秒；本次确认写入 now+latest_aftersale_time 天）", example = "1700604800")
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

		@Schema(description = "支付类型：01 微信正扫 / 02 支付宝正扫 / 03 银联正扫 / 05 微信公众号 / 06 支付宝小程序 / 07 微信小程序 / 08-13 直连/app 等", example = "07")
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

		@Schema(description = "订单来源端：pc / h5 / wxapp / aliapp / unknow / dianwu（可 null）", example = "wxapp")
		public String source_from;

		@Schema(description = "自配送状态：CONFIRMING / RECEIVEORDER / PACKAGED / DELIVERING / DONE / NOTMERCHANT", example = "DONE")
		public String self_delivery_status;

		@Schema(description = "自配送员 ID", example = "0")
		public Long self_delivery_operator_id;

		@Schema(description = "自配送费用（integer）", example = "0")
		public Integer self_delivery_fee;

		@Schema(description = "自配送预约时间（Unix 秒）", example = "0")
		public Integer self_delivery_time;

		@Schema(description = "供应商 ID", example = "0")
		public Integer supplier_id;

		@Schema(description = "自配送送达时间（Unix 秒；可 null）", example = "1700000000")
		public Long self_delivery_end_time;

		@Schema(description = "线下支付状态：-1 未上传凭证 / 0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消", example = "-1")
		public Integer offline_payment_status;

		@Schema(description = "开方状态：0 不需要 / 1 未开方 / 2 已开方", example = "0")
		public Integer prescription_status;

		@Schema(description = "开票状态：DONE / PENDING / PARTAIL", example = "PENDING")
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
				description = "订单优惠详情数组（恒在；存储 discount_info JSON 原样透传，键集运行时决定；"
						+ "无存储值时降级解析 coupon_discount_desc/member_discount_desc 并恒追加 type=coupon_discount/member_discount；"
						+ "代码/测试证实键：type（coupon_discount/member_discount/cash_discount/full_minus 等）/ info / rule / discount_fee；"
						+ "证据 OrderDiscountInfoSupport.entriesFromParsed:122-140、buildDiscountInfo:247-277、"
						+ "WxappOrderDetailMarkdownFilterSupportTest.entry:98-105；example 为真实键样例）",
				example = "[{\"type\":\"coupon_discount\",\"info\":\"满减\",\"rule\":\"满减\",\"discount_fee\":10}]")
		public List<Map<String, Object>> discount_info;
	}
}