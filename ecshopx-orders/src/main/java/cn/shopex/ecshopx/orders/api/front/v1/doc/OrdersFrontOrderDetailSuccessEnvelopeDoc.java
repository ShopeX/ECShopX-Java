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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderDetailDistributorInfoDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderDetailOrderInfoDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersOrderDetailTradeRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；H5 订单详情成功信封（标准 ApiResult，front WxappOrderController.getOrderDetail，@DataPass）。
 * 证据链：WxappOrderDetailService.getOrderDetail —— order_id 前缀路由（CZ=充值 bundle 2 键；TD=trade 回查 canonical，
 * canonical null → []）；assoc 查无/orderInfo 空 → []；effectiveOrderType 三管道（normal 系 buildOrderBundle
 * checkaftersales=true detailFrom=from 参数 / membercard / supplier_order）。
 * **访问 gate**：本人（claims.user_id>0 且=订单 user_id）或 self_delivery_operator_id 命中订单配送员，否则 []
 * （prescription_order_random 真值仅记日志不拦截——但后续仍 return []，见代码 else 分支）。
 * 主形态 data=bundle 5 键（orderInfo/tradeInfo/tradeList/cancelData/afterSaleInfo）+ offline_aftersales_is_open（恒在，平台设置或 null）
 * + distributor（normal 管道；=orderInfo.distributor_info 同对象）。
 * orderInfo（allOf 复用 admin OrdersOrderDetailOrderInfo 163 键上限）**wxapp 差量**：
 * +delivery_info（发货单 4 键行数组）/pickupcode_status Boolean/is_split Boolean/logistics_items（物流行拆分）/
 * promotion_discount Int（重算）/item_fee_new Int（重算）/invoice_id/invoice_info（空 {} → parity []）/invoice_status Int/
 * invoice_able Boolean/invoice_amount Int（行级扣除退款）/promoter_user_id Long/salespersonInfo 3 空键/
 * distributor_name String/distributor_info（店铺 77 键或自营 73 键占位）/is_employee_purchase/employee_purchase_tag（条件）/
 * subdistrict_parent/subdistrict/offline_pay_name/app_pay_type_desc（parity）；
 * −parity 移除 3 键（coupon_discount_desc/member_discount_desc/original_order_id）；行 −5 键 +medicine_symptom []/item_fee_new/market_fee；
 * mark_down 优惠条目过滤；**@DataPass + x-datapass-block header 真值**：receiver_name/receiver_mobile/receiver_address 脱敏。
 * tradeInfo/tradeList camelCase 51 键（tradeSnakeToPhpCamel）；cancelData 空 {} → []。只读（Redis 读若干配置）。
 */
@Schema(name = "OrdersFrontOrderDetailSuccessEnvelope")
public class OrdersFrontOrderDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**三形态**：订单详情 bundle（主）/ CZ 充值 bundle（2 键）/ []（查无/归属不符）",
			oneOf = {
				OrdersFrontOrderDetailDataDoc.class,
				OrdersFrontOrderDetailRechargeDataDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontOrderDetailData",
			description = "订单详情 bundle（5 键 + offline_aftersales_is_open 恒在 + distributor normal 管道；CZ/membercard 无 distributor）")
	public static class OrdersFrontOrderDetailDataDoc {

		@Schema(description = "订单信息（admin 163 键上限 + wxapp 差量键，见 OrdersFrontOrderDetailOrderInfo）")
		public OrdersFrontOrderDetailOrderInfoDoc orderInfo;

		@Schema(description = "最新交易（camelCase 51 键；无交易 {}；CZ 仅 orderId/tradeState 2 键）")
		public OrdersOrderDetailTradeRowDoc tradeInfo;

		@Schema(description = "支付成功交易列表（camelCase 51 键行；无 []；CZ/membercard 无此键〔membercard 恒 []〕）")
		public List<OrdersOrderDetailTradeRowDoc> tradeList;

		@Schema(description = "取消申请（9 键；无申请 parity 归一 []）")
		public OrdersOrderDetailSuccessEnvelopeDoc.OrdersOrderDetailCancelDataDoc cancelData;

		@Schema(description = "售后列表信封（{list,total_count}；无售后 list=[]）")
		public OrdersOrderDetailSuccessEnvelopeDoc.OrdersOrderDetailAfterSaleInfoDoc afterSaleInfo;

		@Schema(description = "线下售后开关（**恒在**；平台 order_validity 设置 offline_aftersales 原值；无设置 null）", example = "0")
		public Object offline_aftersales_is_open;

		@Schema(description = "店铺信息（**normal 管道**；=orderInfo.distributor_info 同对象；77 键上限/自营 73 键占位）")
		public OrdersOrderDetailDistributorInfoDoc distributor;
	}

	@Schema(name = "OrdersFrontOrderDetailOrderInfo", allOf = {OrdersOrderDetailOrderInfoDoc.class},
			description = "订单信息（allOf admin 163 键上限〔parity 移除 3 键已含〕；wxapp 差量键见下；行内 item_fee_new/market_fee 重算 + medicine_symptom 缺省 []；"
					+ "DataPass 遮罩 receiver 三键；invoice_info 空 {} parity → []）")
	public static class OrdersFrontOrderDetailOrderInfoDoc {

		@Schema(description = "发货单数组（orders_delivery 升序；恒 4 键 delivery_code/delivery_corp/delivery_corp_name/delivery_time；无 []）",
				example = "[{\"delivery_code\":\"SF123\",\"delivery_corp\":\"shunfeng\",\"delivery_corp_name\":\"顺丰速运\",\"delivery_time\":1765123200}]")
		public List<Map<String, Object>> delivery_info;

		@Schema(description = "自提码开关（Boolean；pickupcode 配置，缺省 false）", example = "false")
		public Boolean pickupcode_status;

		@Schema(description = "是否拆单（Boolean；物流行与普通行并存 true；memberCard/service assoc 不拆分无此键）", example = "false")
		public Boolean is_split;

		@Schema(description = "物流行数组（is_logistics 真值行拆出；结构同 items；无 []）")
		public List<Map<String, Object>> logistics_items;

		@Schema(description = "促销优惠合计（分 Int 重算：discount_info 中 full_minus/full_discount/member_tag_targeted_promotion 之和）", example = "0")
		public Integer promotion_discount;

		@Schema(description = "商品净额（分 Int 重算：total_fee−freight_fee+point_fee+coupon_discount+promotion_discount）", example = "20000")
		public Integer item_fee_new;

		@Schema(description = "首张可展示发票 ID（无 → 0）", example = "0")
		public Object invoice_id;

		@Schema(description = "发票信息（首张发票 invoice_info Map；**空 {} 经 parity → []**）", example = "[]")
		public Object invoice_info;

		@Schema(description = "发票状态（checkoutInvoiceStatus Int 0/1）", example = "1")
		public Integer invoice_status;

		@Schema(description = "可开票（invoice_status≠0）", example = "true")
		public Boolean invoice_able;

		@Schema(description = "可开票金额（分 Int；行 total_fee 扣除已退款求和）", example = "20000")
		public Integer invoice_amount;

		@Schema(description = "推广人会员 ID（Long；assoc promoter_user_id，≤0 → 0）", example = "0")
		public Long promoter_user_id;

		@Schema(description = "业务员信息（恒 3 空键 {user_id:\"\",name:\"\",mobile:\"\"}）", example = "{\"user_id\":\"\",\"name\":\"\",\"mobile\":\"\"}")
		public Map<String, Object> salespersonInfo;

		@Schema(description = "店铺名（distributor_info.name；自营「平台自营」）", example = "示例门店")
		public String distributor_name;

		@Schema(description = "店铺信息（normal 管道；77 键上限或自营 73 键占位；wxapp parity 移除 source_from/show_mobile/show_salesperson/distributor_category_id/merchant_name，review_status 数字→Boolean）")
		public OrdersOrderDetailDistributorInfoDoc distributor_info;

		@Schema(description = "企业购标记（**条件**：员工购活动行存在恒 true）", example = "true")
		public Boolean is_employee_purchase;

		@Schema(description = "企业购标签（**条件**：同上恒「企业购」）", example = "企业购")
		public String employee_purchase_tag;

		@Schema(description = "父街道名（parity；subdistrict_parent_id 查名，无 \"\"）", example = "")
		public String subdistrict_parent;

		@Schema(description = "街道名（parity；subdistrict_id 查名，无 \"\"）", example = "")
		public String subdistrict;

		@Schema(description = "线下支付名（parity 条件键；offline_pay 配置名或 null）", example = "null")
		public String offline_pay_name;

		@Schema(description = "支付类型描述（parity；配置映射或缺省「微信小程序」）", example = "微信小程序")
		public String app_pay_type_desc;
	}

	@Schema(name = "OrdersFrontOrderDetailRechargeData", description = "CZ 充值 bundle（恒 2 键）")
	public static class OrdersFrontOrderDetailRechargeDataDoc {

		@Schema(description = "充值单信息（恒 8 键）")
		public OrdersFrontOrderDetailRechargeOrderInfoDoc orderInfo;

		@Schema(description = "交易信息（恒 2 键 orderId/tradeState）")
		public OrdersFrontOrderDetailRechargeTradeInfoDoc tradeInfo;
	}

	@Schema(name = "OrdersFrontOrderDetailRechargeOrderInfo", description = "充值单信息（恒 8 键）")
	public static class OrdersFrontOrderDetailRechargeOrderInfoDoc {

		@Schema(description = "充值单号（deposit_trade_id）", example = "CZ202612070001")
		public Object order_id;

		@Schema(description = "恒空串", example = "")
		public String order_type;

		@Schema(description = "支付方式（deposit_trade 原值）", example = "wxpay")
		public Object pay_type;

		@Schema(description = "恒空串", example = "")
		public String point;

		@Schema(description = "标题（deposit_trade.detail）", example = "余额充值")
		public Object title;

		@Schema(description = "充值金额（分 Int）", example = "10000")
		public Integer total_fee;

		@Schema(description = "创建时间（**当前服务器时间** Unix 秒 Int，非下单时间）", example = "1765123200")
		public Integer create_time;

		@Schema(description = "订单状态（trade_status=SUCCESS → DONE；否则 NOTPAY）", example = "DONE")
		public String order_status;
	}

	@Schema(name = "OrdersFrontOrderDetailRechargeTradeInfo", description = "充值交易信息（恒 2 键）")
	public static class OrdersFrontOrderDetailRechargeTradeInfoDoc {

		@Schema(description = "充值单号", example = "CZ202612070001")
		public Object orderId;

		@Schema(description = "交易状态（deposit_trade.trade_status 原值，null → \"\"）", example = "SUCCESS")
		public String tradeState;
	}
}