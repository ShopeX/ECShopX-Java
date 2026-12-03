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
 * 仅 OpenAPI 文档；设置发票协议成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * InvoiceController.setInvoiceProtocol:959）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用：写 Redis 键 invoice_protocol_{company_id}（整包 merged JSON；序列化失败 → 422「保存失败」；
 * Redis 连接异常未捕获 → 真实 500）；无 DB/异步/第三方；@ShopLog 非 GET 操作员日志。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceProtocolSetSuccessEnvelope")
public class OrdersInvoiceProtocolSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public OrdersInvoiceProtocolSetDataDoc data;

	@Schema(name = "OrdersInvoiceProtocolSetData")
	public static class OrdersInvoiceProtocolSetDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}