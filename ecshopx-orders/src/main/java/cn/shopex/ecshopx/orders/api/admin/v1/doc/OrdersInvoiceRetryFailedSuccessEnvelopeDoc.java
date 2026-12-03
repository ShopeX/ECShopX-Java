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
 * 仅 OpenAPI 文档；重新开票成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * InvoiceController.retryFailedInvoice:736）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用（InvoiceRetryFailedService.retryFailedInvoice:97-110）：UPDATE orders_invoice SET invoice_status=pending/
 * try_times=原值+1（按 id；0 行 → 422「重新开票失败」）+ INSERT orders_invoice_log（admin/重新开票/发票快照，
 * createInvoiceLog:116-143 异常吞掉仅记日志）；后续开票由 pending 状态的既有开票流程拾取（本方法不直接 dispatch）；
 * @ShopLog 非 GET 操作员日志。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceRetryFailedSuccessEnvelope")
public class OrdersInvoiceRetryFailedSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重新开票结果（恒 1 键）")
	public OrdersInvoiceRetryFailedDataDoc data;

	@Schema(name = "OrdersInvoiceRetryFailedData")
	public static class OrdersInvoiceRetryFailedDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}