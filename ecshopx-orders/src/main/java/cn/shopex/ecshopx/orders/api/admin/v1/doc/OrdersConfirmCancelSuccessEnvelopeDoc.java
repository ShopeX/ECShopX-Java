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
 * 仅 OpenAPI 文档；确认取消审核成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.confirmOrderCancel:1033-1036）。data 为审核后重读取消单视图
 * {@code AdminOrderPassRefundService.cancelOrderRowToResponseMap}:143-178（21 键，原生类型：
 * cancel_id/company_id/supplier_id/total_fee 数字、order_id 字符串、fee_rate 浮点；类型证据 CancelOrders 域）：
 * <ul>
 * <li>同意（抽象分支 passRefund:185-297）→ 21 键 + action="pass_refund" = 22 键；
 * 取消单 progress=2/refund_status=AUDIT_SUCCESS；</li>
 * <li>拒绝（rejectCancelAuditAfterRefundReady:299-377）→ 21 键（无 action）；
 * 取消单 progress=4/refund_status=SHOP_CHECK_FAILS/shop_reject_reason=入参理由；</li>
 * <li>积分商城（transactionalPointsmallOne:379-468，逐笔 REQUIRES_NEW，返回最后一笔）→ 21 键（无 action），
 * 同意 progress=2/AUDIT_SUCCESS，拒绝 progress=4/SHOP_CHECK_FAILS。</li>
 * </ul>
 * 副作用（事务内）：UPDATE aftersales_refund（AUDIT_SUCCESS/REFUSE）+ orders_cancel_orders + 主单/关联单/条件供应商子单
 * CANCEL+SUCCESS 或 FAILS + 库存/优惠恢复 + 发票状态 cancel（同意）+ 佣金关闭 + order_profit 置 0 + 积分退还 + 流程日志 publish
 * + PAYED 聚水潭/旺店通 trade-cancel dispatch（action=pass_refund）+ 达达 rel 状态（同意置 5；拒审 5 → 第三方 reAddOrder 并回置 1）
 * + 员工内购恢复；（提交后）SaasErpOrderSyncSpringEvent + 第三方 trade 更新（同意）/ SaaS ERP 退款取消 + 旺店通（拒审）。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="order.cancel.info")（与取消申请信息共用别名）。
 */
@Schema(name = "OrdersConfirmCancelSuccessEnvelope")
public class OrdersConfirmCancelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核后取消单视图（21 键；同意抽象分支另含 action，共 22 键）")
	public OrdersConfirmCancelDataDoc data;

	/** 取消单视图。证据：cancelOrderRowToResponseMap:143-178 + passRefund:294-296 action；类型见 CancelOrders 域。 */
	@Schema(name = "OrdersConfirmCancelData")
	public static class OrdersConfirmCancelDataDoc {

		@Schema(description = "取消单 ID（数字）", example = "1001")
		public Long cancel_id;

		@Schema(description = "订单号（**字符串**）", example = "202311010001")
		public String order_id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "供应商 ID（数字；平台/店铺取消 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "门店 ID（数字；null 归一 0）", example = "0")
		public Long shop_id;

		@Schema(description = "用户 ID（数字；可 null）", nullable = true, example = "1")
		public Long user_id;

		@Schema(description = "分销商 ID（数字；null 归一 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "订单类型（如 normal；可 null）", nullable = true, example = "normal")
		public String order_type;

		@Schema(description = "订单金额（分，数字）", example = "90")
		public Long total_fee;

		@Schema(description = "处理进度：同意 2 处理中（退款已审核）/ 拒绝 4 已驳回；域枚举 0 待处理/1 已取消/2 处理中/3 已完成/4 已驳回", example = "2")
		public Integer progress;

		@Schema(description = "取消来源：buyer 用户取消 / shop 商家取消", example = "shop")
		public String cancel_from;

		@Schema(description = "取消原因文案（可 null）", nullable = true, example = "客户现在不想购买")
		public String cancel_reason;

		@Schema(description = "商家拒绝理由（拒审写入入参 shop_reject_reason；同意/新申请为 null）", nullable = true)
		public String shop_reject_reason;

		@Schema(description = "退款状态：同意 AUDIT_SUCCESS 审核成功待退款 / 拒绝 SHOP_CHECK_FAILS 商家审核不通过", example = "AUDIT_SUCCESS")
		public String refund_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒，本次审核写入；可 null）", nullable = true, example = "1700000000")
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

		@Schema(description = "审核动作（**仅同意抽象分支返回**，固定 pass_refund；拒绝/积分商城分支省略该键）", example = "pass_refund")
		public String action;
	}
}