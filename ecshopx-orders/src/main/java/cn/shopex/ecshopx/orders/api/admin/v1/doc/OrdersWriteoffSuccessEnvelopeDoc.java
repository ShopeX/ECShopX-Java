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
 * 仅 OpenAPI 文档；自提核销成功信封（**标准 ApiResult**，OrderController.orderWriteoff:3799）。
 * data **双形态异构**（AdminOrderWriteoffService.orderWriteoff:76-151）：
 * service 族（service/service_groups/groups/service_seckill）→ **assoc 行 36 键**（OrdersWriteoffServiceAssocData；
 * coupon/member_discount_desc 恒 []）；
 * normal 族 → 核销后重查订单 toServiceOrderData（**126 键订单视图**，字段与 OrdersConfirmReceiptData 同源；
 * order_id Long/company_id 存储值；ziti_status/order_status/delivery_status=DONE）。
 * 副作用（@Transactional）：normal 主单/商品行/assoc DONE 族 + left_aftersales_num=Σnum + 自动关闭售后时间 +
 * 流程日志（提交后异步）+ 微信发货上报/ERP trade 同步；service 主单/assoc DONE + 子单处理 + 流程日志。
 * **admin 路径 requirePendingZiti=false**（不校验 ziti PENDING，UPDATE 0 行才拦截「订单状态已变更，无法核销」）。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="order.writeoff.set")。
 */
@Schema(name = "OrdersWriteoffSuccessEnvelope")
public class OrdersWriteoffSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "核销结果（**双形态**：service 族 assoc 行 36 键 / normal 族 toServiceOrderData 126 键订单视图）",
			oneOf = {
				OrdersWriteoffServiceAssocDataDoc.class,
				OrdersConfirmReceiptSuccessEnvelopeDoc.OrdersConfirmReceiptDataDoc.class
			})
	public Object data;
}