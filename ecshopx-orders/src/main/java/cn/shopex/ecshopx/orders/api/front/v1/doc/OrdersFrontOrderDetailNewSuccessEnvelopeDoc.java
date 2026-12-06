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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaolistOrderInfoDoc;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；H5 订单详情新成功信封（标准 ApiResult，front WxappOrderController.getOrderDetailNew）。
 * 证据链：WxappOrderDetailNewService.getOrderDetailNew ——
 * order_id 前缀路由：**CZ**=充值单（deposit_trade 12 键摘要）；**TD**=trade 前缀回查 canonical order_id；
 * 其他按 order_associations（company+order_id）→ effectiveOrderType 三管道：
 * normal 系（AdminNormalOrderDetailService.buildOrderBundle checkaftersales=true detailFrom=front_list）/
 * membercard（kaquan_vip_grade_order 21 列 + 覆写 9 键 + trade.pay_type）/ supplier_order（同 normal 管道）。
 * **归属校验**：result.user_id ≠ claims.user_id → data=[]（不报错）。
 * 主形态 data 恒 12 键（order_id/user_id/order_type/pay_type/point Int/title/total_fee Int/create_time Int/
 * payDate=trade.timeExpire 字符串或 ""/tradeId 字符串或 ""/payStatus=success|fail/**orderInfo={invoice_record:订单详情树}**）。
 * orderInfo.invoice_record=buildOrderBundle orderInfo（allOf 复用 OrdersFapiaolistOrderInfo 153 键，checkaftersales=true 同 admin 发票行形态；
 * **无 admin parity 归一/DataPass**）− mark_down 优惠条目（stripMarkDown 过滤 order/行 discount_info）
 * + invoice_id（首张发票 id 或 0）/invoice_info（发票行 invoice_info Map 或 {}）/invoice_status（checkout 判定 Int）/
 * invoice_able（≠0 Boolean）/invoice_amount（可展示状态发票金额合计分 Int）5 键。
 * 只读无副作用。
 */
@Schema(name = "OrdersFrontOrderDetailNewSuccessEnvelope")
public class OrdersFrontOrderDetailNewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**三形态**：订单摘要（主，12 键）/ 充值单摘要（CZ 前缀 11 键）/ []（归属不符）",
			oneOf = {
				OrdersFrontOrderDetailNewDataDoc.class,
				OrdersFrontOrderDetailNewRechargeDataDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontOrderDetailNewData", description = "订单摘要（恒 12 键；orderInfo 内嵌发票记录树）")
	public static class OrdersFrontOrderDetailNewDataDoc {

		@Schema(description = "订单号（字符串；TD 前缀已转 canonical）", example = "202612070001")
		public String order_id;

		@Schema(description = "下单会员 ID（orderInfo 原值）", example = "101")
		public Object user_id;

		@Schema(description = "订单类型（orderInfo 原值：normal/service/membercard 等）", example = "normal")
		public Object order_type;

		@Schema(description = "支付方式（orderInfo 原值；membercard 取首笔 trade.pay_type）", example = "wxpay")
		public Object pay_type;

		@Schema(description = "积分（Int；null → 0）", example = "0")
		public Integer point;

		@Schema(description = "订单标题（null → \"\"）", example = "示例商品")
		public String title;

		@Schema(description = "总额（分 Int）", example = "20500")
		public Integer total_fee;

		@Schema(description = "创建时间（Unix 秒 Int）", example = "1765123200")
		public Integer create_time;

		@Schema(description = "支付时间（trade.timeExpire 字符串；无 trade/无值 \"\"）", example = "1765124100")
		public String payDate;

		@Schema(description = "交易单号（trade.tradeId 字符串；无 \"\"）", example = "T202612070001")
		public String tradeId;

		@Schema(description = "支付状态（trade.tradeState=SUCCESS → success；否则 fail）", example = "success")
		public String payStatus;

		@Schema(description = "订单详情包装（恒 1 键 invoice_record）")
		public OrdersFrontOrderDetailNewOrderInfoWrapDoc orderInfo;
	}

	@Schema(name = "OrdersFrontOrderDetailNewOrderInfoWrap", description = "订单详情包装（恒 1 键）")
	public static class OrdersFrontOrderDetailNewOrderInfoWrapDoc {

		@Schema(description = "发票记录树（订单详情 153 键基础〔mark_down 优惠已过滤〕+ 发票 5 键）")
		public OrdersFrontOrderDetailNewInvoiceRecordDoc invoice_record;
	}

	@Schema(name = "OrdersFrontOrderDetailNewInvoiceRecord", allOf = {OrdersFapiaolistOrderInfoDoc.class},
			description = "发票记录树（allOf 复用 OrdersFapiaolistOrderInfo 153 键〔checkaftersales=true 同 admin；无 parity 归一/DataPass〕；"
					+ "order/行 discount_info 已剔除 mark_down 条目；+ 发票 5 键）")
	public static class OrdersFrontOrderDetailNewInvoiceRecordDoc {

		@Schema(description = "首张可展示发票 ID（pending/in_process/success/failed，id DESC 首行；无 → 0）", example = "1")
		public Object invoice_id;

		@Schema(description = "发票信息（首张发票 invoice_info JSON Map；无 → {}）", example = "{}")
		public Map<String, Object> invoice_info;

		@Schema(description = "发票状态（checkoutInvoiceStatus 判定 Int 0/1：配置关闭/CANCEL/WAIT_PROCESS/NOTPAY+apply_type=2 → 0）", example = "1")
		public Integer invoice_status;

		@Schema(description = "可开票（invoice_status≠0）", example = "true")
		public Boolean invoice_able;

		@Schema(description = "已开票金额合计（分 Int；pending/in_process/success/failed 状态 invoice_amount 求和）", example = "0")
		public Integer invoice_amount;
	}

	@Schema(name = "OrdersFrontOrderDetailNewRechargeData", description = "充值单摘要（order_id CZ 前缀；恒 11 键）")
	public static class OrdersFrontOrderDetailNewRechargeDataDoc {

		@Schema(description = "充值单号（deposit_trade_id）", example = "CZ202612070001")
		public Object order_id;

		@Schema(description = "会员 ID", example = "101")
		public Object user_id;

		@Schema(description = "恒 recharge", example = "recharge")
		public String order_type;

		@Schema(description = "支付方式（deposit_trade 原值）", example = "wxpay")
		public Object pay_type;

		@Schema(description = "恒 0", example = "0")
		public Integer point;

		@Schema(description = "标题（充值N元，两位小数）", example = "充值100.00元")
		public String title;

		@Schema(description = "充值金额（分 Int）", example = "10000")
		public Integer total_fee;

		@Schema(description = "创建时间（time_start Unix 秒 Int）", example = "1765123200")
		public Integer create_time;

		@Schema(description = "支付时间（time_expire 字符串；null → \"\"）", example = "1765124100")
		public String payDate;

		@Schema(description = "渠道交易号（transaction_id 字符串；null → \"\"）", example = "4200001234202612070001")
		public String tradeId;

		@Schema(description = "支付状态（trade_status=SUCCESS → success；否则 fail）", example = "success")
		public String payStatus;
	}
}