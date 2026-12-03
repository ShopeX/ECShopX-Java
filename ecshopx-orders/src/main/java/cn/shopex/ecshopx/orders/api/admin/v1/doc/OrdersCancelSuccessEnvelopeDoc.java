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

/**
 * 仅 OpenAPI 文档；取消订单成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.cancelOrder:1007-1009）。data 两形态（路由证据 AdminOrderCancelService.cancelOrder:95-112，
 * 路由锁定测试 AdminOrderCancelServiceTradeRefundRoutingProbeTest）：
 * <ul>
 * <li>delivery_status=PENDING（supplier 会话按 supplier_order.delivery_status）→ 整单取消
 * {@code AdminNormalOrderFullCancelService.execute}:165-384，data=cancelToMap:741-769 恒 21 键取消单视图
 * （NOTPAY → progress=3/refund_status=SUCCESS；PAYED → progress=0/refund_status=WAIT_CHECK；
 * 字段类型证据 CancelOrders 域 orders_cancel_orders；fee_type/fee_rate/fee_symbol 新插入取域默认 CNY/1/￥，
 * fee_rate 经 Math.round 输出整数）。</li>
 * <li>非 PENDING → 部分取消 {@code AdminNormalOrderPartialCancelService.execute}:69-199（要求 PAYED+PARTAIL），
 * data={@code AftersalesShopPartialCancelCreateService.createForShopPartialCancel}:325-333 恒 7 键售后视图
 * （aftersales_bn=yyyyMMdd+7 位随机数，genAftersalesBnLong:592-596）。</li>
 * </ul>
 * 副作用（事务内）：整单 INSERT orders_cancel_orders（repeat_cancel/已驳回可 UPDATE 重申）+ NOTPAY 关单/库存优惠恢复/积分退还
 * 或 PAYED 退款单创建 + 条件达达第三方取消 + 发票状态 cancel + 流程日志 + 聚水潭/旺店通 dispatch + SaasErp SpringEvent；
 * 部分取消 INSERT aftersales/aftersales_detail/aftersales_refund（ONLY_REFUND）+ items.cancel_item_num 累加 +
 * 供应商子单收口/主单 reconcile + Redis 售后统计 + auto_aftersales 自动审核；
 * （提交后）TradeRefund/NormalOrderCancel/售后通知/旺店通售后等 dispatch。@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="order.cancel")。
 */
@Schema(name = "OrdersCancelSuccessEnvelope")
public class OrdersCancelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "取消结果：整单取消（delivery_status=PENDING）恒 21 键取消单视图；部分取消（非 PENDING）恒 7 键售后视图",
			oneOf = {OrdersCancelFullDataDoc.class, OrdersCancelPartialDataDoc.class})
	public Object data;

	/** 整单取消视图 21 键。证据：AdminNormalOrderFullCancelService.cancelToMap:741-769；类型见 CancelOrders 域。 */
	@Schema(name = "OrdersCancelFullData")
	public static class OrdersCancelFullDataDoc {

		@Schema(description = "取消单 ID（**字符串**；插入/重申后恒有值）", example = "1001")
		public String cancel_id;

		@Schema(description = "订单号（**字符串**）", example = "202311010001")
		public String order_id;

		@Schema(description = "公司 ID（**字符串**）", example = "1")
		public String company_id;

		@Schema(description = "门店 ID（数字；null 归一 0）", example = "0")
		public Long shop_id;

		@Schema(description = "用户 ID（**字符串**）", example = "1")
		public String user_id;

		@Schema(description = "分销商 ID（**字符串**；null 归一 \"0\"）", example = "0")
		public String distributor_id;

		@Schema(description = "订单类型（本端点前置校验恒 normal）", example = "normal")
		public String order_type;

		@Schema(description = "订单金额（分，**字符串**）", example = "90")
		public String total_fee;

		@Schema(description = "处理进度：0 待处理（已付取消待审核）/ 3 已完成（未付直接关单）；域枚举 0 待处理/1 已取消/2 处理中/3 已完成/4 已驳回", example = "3")
		public Integer progress;

		@Schema(description = "取消来源（本端点整单路径强制 shop）", example = "shop")
		public String cancel_from;

		@Schema(description = "取消原因文案（cancel_reason 键对应文案，如 1 → 客户现在不想购买）", example = "客户现在不想购买")
		public String cancel_reason;

		@Schema(description = "商家拒绝理由（新插入/重申置 null；可 null）", nullable = true)
		public String shop_reject_reason;

		@Schema(description = "退款状态：未付取消 SUCCESS / 已付取消 WAIT_CHECK（域枚举 READY/AUDIT_SUCCESS/SUCCESS/SHOP_CHECK_FAILS/CANCEL/PROCESSING/FAILS）", example = "SUCCESS")
		public String refund_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "货币类型（新插入取域默认 CNY；重申取库值）", example = "CNY")
		public String fee_type;

		@Schema(description = "货币汇率（Math.round 后整数输出；新插入取域默认 1）", type = "integer", example = "1")
		public Long fee_rate;

		@Schema(description = "货币符号（新插入取域默认 ￥）", example = "￥")
		public String fee_symbol;

		@Schema(description = "消费积分（null 归一 0）", example = "0")
		public Integer point;

		@Schema(description = "支付方式（如 wechat/alipay/offline_pay；未付为空串）", example = "wechat")
		public String pay_type;

		@Schema(description = "供应商 ID（数字；平台/店铺取消 0，supplier 会话为子单供应商）", example = "0")
		public Long supplier_id;
	}

	/** 部分取消售后视图 7 键。证据：AftersalesShopPartialCancelCreateService.createForShopPartialCancel:325-333。 */
	@Schema(name = "OrdersCancelPartialData")
	public static class OrdersCancelPartialDataDoc {

		@Schema(description = "售后单号（yyyyMMdd+7 位随机数，数字）", example = "202311141234567")
		public Long aftersales_bn;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "订单号（数字）", example = "202311010001")
		public Long order_id;

		@Schema(description = "用户 ID（数字）", example = "1")
		public Long user_id;

		@Schema(description = "退款金额（分；剩余未发货明细按比例合计）", example = "90")
		public Integer refund_fee;

		@Schema(description = "退款积分（剩余未发货明细按比例合计）", example = "0")
		public Integer refund_point;

		@Schema(description = "供应商 ID（最后一条取消明细的供应商；平台自营 0）", example = "0")
		public Integer supplier_id;
	}
}