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
 * 仅 OpenAPI 文档；线下转账审核成功信封（**标准 ApiResult**，{@code ApiResult.ok({result:重查行})}，
 * OfflinePaymentController.doCheck:130-132）。data 恒 1 键 result（审核后 offline_payment 重查行，24 键，见 OrdersOfflinePaymentRow）。
 * 副作用：Redis 锁 offline_pay_check:{id}（3s，占用 → 422「系统繁忙，请稍后再试」）；TransactionTemplate 内——
 * 通过：UPDATE offline_payment（check_status=1/pay_fee 取整/账户与付款字段）+ orders_normal_orders.offline_payment_status=1 +
 * trade NOTPAY→SUCCESS（trade_no=MMdd-序号，共享 Redis 计数 86400s）+ 2 条流程日志 + trade-finish 发布
 * （CSV-292 offline 发布器，同步监听可桥接商城订单 pay-success 异步扇出）；
 * 拒绝：UPDATE offline_payment check_status=2/remark 截断 500 + offline_payment_status=2 + 1 条流程日志（不发 trade-finish）。
 * 流程日志经 OrderProcessLogPublishPort 事务提交后异步 Redis 队列。@Activated(routeAlias="order.offline_payment.do_check")。
 */
@Schema(name = "OrdersOfflinePaymentDoCheckSuccessEnvelope")
public class OrdersOfflinePaymentDoCheckSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核结果（恒 1 键）")
	public OrdersOfflinePaymentDoCheckDataDoc data;

	@Schema(name = "OrdersOfflinePaymentDoCheckData")
	public static class OrdersOfflinePaymentDoCheckDataDoc {

		@Schema(description = "审核后线下转账单行（24 键，见 OrdersOfflinePaymentRow）")
		public OrdersOfflinePaymentRowDoc result;
	}
}