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
 * 仅 OpenAPI 文档；设置发票号成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("success",true))}，
 * AdminOrderUpdateInvoiceNumberService:128）。data 恒 1 键 success（布尔，固定 true）。
 * 副作用：SELECT order_associations/orders_normal_orders 校验；UPDATE orders_normal_orders.invoice_number
 * （0 行 → 422「未查询到更新数据」）；无 @ShopLog 操作员日志；无异步/第三方。
 * 业务失败均无嵌入码 BadRequest/ResourceException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 * @Activated(routeAlias="order.invoicenumber.set")。
 */
@Schema(name = "OrdersInvoiceNumberSuccessEnvelope")
public class OrdersInvoiceNumberSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public OrdersInvoiceNumberDataDoc data;

	@Schema(name = "OrdersInvoiceNumberData")
	public static class OrdersInvoiceNumberDataDoc {

		@Schema(description = "设置成功标记，固定 true", example = "true")
		public Boolean success;
	}
}
