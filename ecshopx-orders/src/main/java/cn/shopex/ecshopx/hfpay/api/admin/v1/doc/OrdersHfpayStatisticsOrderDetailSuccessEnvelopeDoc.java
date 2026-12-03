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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

/**
 * 仅 OpenAPI 文档；分账统计详情成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(data))}，
 * HfpayStatisticsOrderRecordController.orderDetail）。data 恒 19 键：
 * SQL 基础 15 列（HfpayStatisticsOrderDetailMapper.xml selectOrderDetailRow:5-29，
 * orders_normal_orders LEFT JOIN distribution_distributor；过滤 order_status NOT IN NOTPAY/PART_PAYMENT/WAIT_GROUPS_SUCCESS
 * 且 pay_status≠NOTPAY → 未支付订单查无 → 422「订单不存在」）
 * − 移除 5 键（delivery_status/receipt_type/ziti_status/cancel_status/is_invoiced，handelOrderStatus:286-290）
 * + 追加 9 键（HfpayStatisticsOrderDetailService.getOrderDetail:76-156）。
 * order_id 字符串化（normalizeOutputTypes:158-163）；order_status 重算（退款状态优先 computeRefundStatus:230-256 →
 * pay/refunding/refundsuccess/refundfail，再 handelOrderStatus:258-291 组合映射）；
 * refund_list 每笔退款拆 2 行（总部手续费 + 店铺退款，按 profitsharing_rate 分账 DOWN 取整）；
 * profit_share_list 按 created_at/detail_id 升序。
 * **只读**：SELECT orders_normal_orders/distributor/aftersales_refund/trade/order_profit_sharing/order_profit_sharing_details；
 * 无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * @Activated(routeAlias="hfpay.statistics.orderDetail")。
 */
@Schema(name = "OrdersHfpayStatisticsOrderDetailSuccessEnvelope")
public class OrdersHfpayStatisticsOrderDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分账统计详情（恒 19 键）")
	public OrdersHfpayStatisticsOrderDetailDataDoc data;

	@Schema(name = "OrdersHfpayStatisticsOrderDetailData")
	public static class OrdersHfpayStatisticsOrderDetailDataDoc {

		@Schema(description = "下单时间（**格式化字符串** yyyy-MM-dd HH:mm:ss，SQL FROM_UNIXTIME）", example = "2023-11-14 22:13:20")
		public String create_time;

		@Schema(description = "订单号（**字符串化**）", example = "202311010001")
		public String order_id;

		@Schema(description = "分账状态：1 未分账 / 2 已分账", example = "1")
		public Integer profitsharing_status;

		@Schema(description = "订单金额（分，**字符串**）", example = "100")
		public String total_fee;

		@Schema(description = "分账手续费（分；total_fee×rate/10000，<1 归 0；SQL 计算）", example = "1.00")
		public BigDecimal charge;

		@Schema(description = "分账费率（**百分比数值**，rate/100 保留 2 位；SQL DECIMAL(15,2)）", example = "1.00")
		public BigDecimal profitsharing_rate;

		@Schema(description = "店铺名称（LEFT JOIN distribution_distributor；自营/查无 → null）", example = "示例店铺")
		public String distributor_name;

		@Schema(description = "分销商 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "订单状态（**重算**：pay 已支付 / refunding 退款中 / refundsuccess 退款成功 / refundfail 退款失败；退款状态优先，再按取消/发货/自提组合映射）", example = "pay")
		public String order_status;

		@Schema(description = "支付类型 01-13（见订单域注释）", example = "07")
		public String app_pay_type;

		@Schema(description = "支付类型描述（映射查无 → 空串）", example = "微信小程序")
		public String app_pay_type_desc;

		@Schema(description = "退款总额（分；排除 CANCEL/REFUSE/REFUNDCLOSE/CHANGE 的 refund_fee 合计）", example = "0")
		public Long refund_fee;

		@Schema(description = "余额（分；total_fee − refund_fee）", example = "100")
		public Long balance;

		@Schema(description = "交易单号（SUCCESS trade；查无 → 空串）", example = "T202311010001")
		public String trade_id;

		@Schema(description = "支付时间（格式化 yyyy-MM-dd HH:mm:ss；trade.time_expire 解析；查无/解析失败 → 空串或原值）", example = "2023-11-14 22:13:20")
		public String pay_time;

		@Schema(description = "汇付分账订单号（order_profit_sharing.hf_order_id；查无 → 空串）", example = "HF202311010001")
		public String hf_order_id;

		@Schema(description = "汇付分账日期（格式化；查无 → 空串）", example = "2023-11-14")
		public String hf_order_date;

		@Schema(description = "退款明细数组（每笔退款拆 2 行：总部手续费行 + 店铺退款行；无退款 → []；元素 5 键）")
		public List<OrdersHfpayStatisticsRefundRowDoc> refund_list;

		@Schema(description = "分账明细数组（created_at/detail_id 升序；元素 3 键；无明细 → []）")
		public List<OrdersHfpayStatisticsShareRowDoc> profit_share_list;
	}

	/** 退款行。证据：buildRefundList:188-202（每笔退款总部 + 店铺 2 行）。 */
	@Schema(name = "OrdersHfpayStatisticsRefundRow")
	public static class OrdersHfpayStatisticsRefundRowDoc {

		@Schema(description = "退款单号（null → 空串）", example = "R202311010001")
		public String refund_bn;

		@Schema(description = "退款 ID（null → 空串）", example = "1")
		public String refund_id;

		@Schema(description = "退款金额（分；总部行 = refund_fee×rate/10000 DOWN 取整；店铺行 = refund_fee − 总部行）", example = "1")
		public Integer refund_fee;

		@Schema(description = "退款状态（原值透传，null → 空串）", example = "SUCCESS")
		public String refund_status;

		@Schema(description = "归属名称（总部行恒「总部」；店铺行 = 订单店铺名）", example = "总部")
		public String distributor_name;
	}

	/** 分账行。证据：getOrderDetail:144-151。 */
	@Schema(name = "OrdersHfpayStatisticsShareRow")
	public static class OrdersHfpayStatisticsShareRowDoc {

		@Schema(description = "创建时间（格式化 yyyy-MM-dd HH:mm:ss；null → 空串）", example = "2023-11-14 22:13:20")
		public String created_at;

		@Schema(description = "归属名称（distributor_id null/0 → 「总部」，否则订单店铺名）", example = "总部")
		public String distributor_name;

		@Schema(description = "分账金额（分；null → 0）", example = "1")
		public Long total_fee;
	}
}