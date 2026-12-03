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
 * 仅 OpenAPI 文档；分账统计列表成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(body))}，
 * HfpayStatisticsOrderRecordController.orderList）。data 恒 2 键 total/list：
 * total = HfpayStatisticsOrderMetricsService.countForOrderListStatistics:86-122（12 键：6 计数 long + 6 金额元字符串 2 位 HALF_UP；
 * 订单笔数/总金额按 order_status 收窄，其余指标同筛选范围）；
 * list = {total_count（countOrders）, data（pageOrders 行数组，create_time 降序分页）}。
 * 行 = SQL 15 列（HfpayStatisticsOrderListMapper.xml pageOrders:152-186，GROUP BY company/order）
 * − enrichListRow 经 handelOrderStatus 移除 4 键（delivery_status/receipt_type/ziti_status/cancel_status）
 * + 追加 refund_fee/app_pay_type_desc = 13 键；order_status 重算（pay/refunding/refundsuccess/refundfail）；
 * **order_id 保持数值**（与详情端点字符串化不同）。
 * order_status 过滤识别 pay/refunding/refundsuccess/refundfail（退款分区交集判定），其余值不过滤。
 * **只读**：SELECT orders/trade/distributor/aftersales_refund 聚合 + 逐行退款查询；无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * @Activated(routeAlias="hfpay.statistics.orderList")。
 */
@Schema(name = "OrdersHfpayStatisticsOrderListSuccessEnvelope")
public class OrdersHfpayStatisticsOrderListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分账统计列表结果（恒 2 键）")
	public OrdersHfpayStatisticsOrderListDataDoc data;

	@Schema(name = "OrdersHfpayStatisticsOrderListData")
	public static class OrdersHfpayStatisticsOrderListDataDoc {

		@Schema(description = "汇总指标（恒 12 键）")
		public OrdersHfpayStatisticsOrderListMetricsDoc total;

		@Schema(description = "分页列表（恒 2 键）")
		public OrdersHfpayStatisticsOrderListWrapperDoc list;
	}

	/** 汇总指标。证据：countForOrderListStatistics:108-121；金额 fenToYuanPlain:289-298（元字符串 2 位 HALF_UP）。 */
	@Schema(name = "OrdersHfpayStatisticsOrderListMetrics")
	public static class OrdersHfpayStatisticsOrderListMetricsDoc {

		@Schema(description = "订单笔数（按 order_status 收窄）", example = "1")
		public Long order_count;

		@Schema(description = "订单总金额（**元字符串 2 位小数**；按 order_status 收窄）", example = "1.00")
		public String order_total_fee;

		@Schema(description = "退款成功订单笔数", example = "0")
		public Long order_refund_count;

		@Schema(description = "退款成功总金额（元字符串）", example = "0.00")
		public String order_refund_total_fee;

		@Schema(description = "退款中订单笔数", example = "0")
		public Long order_refunding_count;

		@Schema(description = "退款中总金额（元字符串）", example = "0.00")
		public String order_refunding_total_fee;

		@Schema(description = "已分账手续费（元字符串）", example = "0.01")
		public String order_profit_sharing_charge;

		@Schema(description = "总手续费（元字符串）", example = "0.01")
		public String order_total_charge;

		@Schema(description = "退款总手续费（元字符串）", example = "0.00")
		public String order_refund_total_charge;

		@Schema(description = "未分账总手续费（元字符串）", example = "0.00")
		public String order_un_profit_sharing_total_charge;

		@Schema(description = "未分账退款总手续费（元字符串）", example = "0.00")
		public String order_un_profit_sharing_refund_total_charge;

		@Schema(description = "未分账手续费（元字符串；未分账总 − 未分账退款总）", example = "0.00")
		public String order_un_profit_sharing_charge;
	}

	@Schema(name = "OrdersHfpayStatisticsOrderListWrapper")
	public static class OrdersHfpayStatisticsOrderListWrapperDoc {

		@Schema(description = "总条数", example = "1")
		public Long total_count;

		@Schema(description = "订单行数组（create_time 降序；行恒 13 键；无匹配 → []）")
		public List<OrdersHfpayStatisticsOrderListRowDoc> data;
	}

	/** 订单行。证据：pageOrders SQL 15 列 + enrichListRow:184-212（移除 4 键 + 追加 2 键）。 */
	@Schema(name = "OrdersHfpayStatisticsOrderListRow")
	public static class OrdersHfpayStatisticsOrderListRowDoc {

		@Schema(description = "下单时间（**格式化字符串** yyyy-MM-dd HH:mm:ss，SQL FROM_UNIXTIME）", example = "2023-11-14 22:13:20")
		public String create_time;

		@Schema(description = "订单号（**数值**，与详情端点字符串化不同）", example = "202311010001")
		public Long order_id;

		@Schema(description = "交易单号（MAX(t.trade_id)；可 null）", example = "T202311010001")
		public String trade_id;

		@Schema(description = "分销商 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "分账状态：1 未分账 / 2 已分账", example = "1")
		public Integer profitsharing_status;

		@Schema(description = "订单金额（分，**字符串**）", example = "100")
		public String total_fee;

		@Schema(description = "分账手续费（分；total_fee×rate/10000，<1 归 0；SQL 计算）", example = "1.00")
		public BigDecimal charge;

		@Schema(description = "分账费率（**百分比数值**，rate/100 保留 2 位；SQL DECIMAL(15,2)）", example = "1.00")
		public BigDecimal profitsharing_rate;

		@Schema(description = "店铺名称（LEFT JOIN；自营/查无 → null）", example = "示例店铺")
		public String distributor_name;

		@Schema(description = "订单状态（**重算**：pay/refunding/refundsuccess/refundfail；退款状态优先，再按取消/发货/自提组合映射）", example = "pay")
		public String order_status;

		@Schema(description = "支付类型 01-13（见订单域注释）", example = "07")
		public String app_pay_type;

		@Schema(description = "退款总额（分；排除 CANCEL/REFUSE/REFUNDCLOSE/CHANGE 的 refund_fee 合计）", example = "0")
		public Long refund_fee;

		@Schema(description = "支付类型描述（映射查无 → 空串）", example = "微信小程序")
		public String app_pay_type_desc;
	}
}