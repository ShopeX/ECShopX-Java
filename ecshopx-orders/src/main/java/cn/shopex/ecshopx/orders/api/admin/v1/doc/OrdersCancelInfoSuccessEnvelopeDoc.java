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
 * 仅 OpenAPI 文档；取消订单申请信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(Object)}，
 * OrderController.getOrderCancelInfo:871-878）。data 两形态（AdminOrderCancelInfoService.getOrderCancelInfo:66-100）：
 * <ul>
 * <li>orders_cancel_orders 查无（company_id+order_id+order_type LIMIT 1）→ {@code Collections.emptyList()} → **data=[] 空数组**；</li>
 * <li>命中 → cancelRowToFullMap:110-134 恒 21 键取消单原生类型视图（cancel_id/order_id/company_id/supplier_id/shop_id/
 * user_id/distributor_id/total_fee 数字，fee_rate 浮点；类型证据 CancelOrders 域 orders_cancel_orders）
 * + freight_fee（orders_normal_orders.freight_fee，订单查无/null 归一 0，:90-98）= 恒 22 键。</li>
 * </ul>
 * 副作用：无（只读 2 次 SELECT；GET 不触发 @ShopLog 操作员日志；无异步/第三方）。
 * @Activated(routeAlias="order.cancel.info")。
 */
@Schema(name = "OrdersCancelInfoSuccessEnvelope")
public class OrdersCancelInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "取消申请信息：命中为对象（恒 22 键，见 OrdersCancelInfoData）；查无取消单为空数组 []（见 empty example）")
	public OrdersCancelInfoDataDoc data;

	/** 取消单视图 22 键。证据：cancelRowToFullMap:110-134 + freight_fee:97-98；类型见 CancelOrders/NormalOrders 域。 */
	@Schema(name = "OrdersCancelInfoData")
	public static class OrdersCancelInfoDataDoc {

		@Schema(description = "取消单 ID（数字）", example = "1001")
		public Long cancel_id;

		@Schema(description = "订单号（数字）", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "供应商 ID（数字；平台/店铺取消 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "门店 ID（数字；可 null）", nullable = true, example = "0")
		public Long shop_id;

		@Schema(description = "用户 ID（数字）", example = "1")
		public Long user_id;

		@Schema(description = "分销商 ID（数字）", example = "0")
		public Long distributor_id;

		@Schema(description = "订单类型（查询按 order_type 原值精确匹配，如 normal；可 null）", nullable = true, example = "normal")
		public String order_type;

		@Schema(description = "订单金额（分，数字）", example = "90")
		public Long total_fee;

		@Schema(description = "处理进度：0 待处理 / 1 已取消 / 2 处理中 / 3 已完成 / 4 已驳回", example = "0")
		public Integer progress;

		@Schema(description = "取消来源：buyer 用户取消 / shop 商家取消", example = "shop")
		public String cancel_from;

		@Schema(description = "取消原因文案（可 null）", nullable = true, example = "客户现在不想购买")
		public String cancel_reason;

		@Schema(description = "商家拒绝理由（可 null）", nullable = true)
		public String shop_reject_reason;

		@Schema(description = "退款状态：WAIT_CHECK 待审核（取消申请写入）/ READY 待审核 / AUDIT_SUCCESS 审核成功待退款 / SUCCESS 退款成功 / SHOP_CHECK_FAILS 商家审核不通过 / CANCEL 撤销退款 / PROCESSING 已发起退款等待到账 / FAILS 退款失败", example = "WAIT_CHECK")
		public String refund_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer update_time;

		@Schema(description = "货币类型", example = "CNY")
		public String fee_type;

		@Schema(description = "货币汇率（浮点原值，如 1.0）", type = "number", example = "1.0")
		public Float fee_rate;

		@Schema(description = "货币符号", example = "￥")
		public String fee_symbol;

		@Schema(description = "消费积分（可 null）", nullable = true, example = "0")
		public Integer point;

		@Schema(description = "支付方式（如 wechat/alipay/offline_pay；可 null）", nullable = true, example = "wechat")
		public String pay_type;

		@Schema(description = "运费（分；orders_normal_orders.freight_fee，订单查无/null 归一 0）", example = "0")
		public Integer freight_fee;
	}
}