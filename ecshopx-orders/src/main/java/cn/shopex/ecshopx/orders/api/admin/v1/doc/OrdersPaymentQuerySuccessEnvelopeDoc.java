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
 * 仅 OpenAPI 文档；支付结果查询成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * NormalOrderController.queryPayment:493）。data 见 OrdersPaymentQueryData（status 驱动多形态）。
 * 失败：BadRequestException 嵌入 400（方法级 badRequest=DINGO_400）→ HTTP 200 {data:{message,status_code:400}}；
 * ResourceException → 嵌入 422。副作用：通道确认成功 CAS trade→SUCCESS + trade-finish 发布 + 延迟单补落库/自动退款。
 * @Activated(routeAlias="order.payment.query")。
 */
@Schema(name = "OrdersPaymentQuerySuccessEnvelope")
public class OrdersPaymentQuerySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付结果（见 OrdersPaymentQueryData）")
	public OrdersPaymentQueryDataDoc data;
}