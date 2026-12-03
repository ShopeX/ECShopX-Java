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
 * 仅 OpenAPI 文档；设置开票配置成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * InvoiceController.setInvoiceSetting:888）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用：写 Redis 键 InvoiceSetting:{company_id}（仅白名单 11 键中出现且非 null 的键，
 * OrderInvoiceSettingService:69-76；JSON 序列化失败 → 422「companys 发票选项设置 JSON 序列化失败」；
 * Redis 写入 DataAccessException → 422「companys 发票选项设置 Redis 写入失败」，InvoiceSettingRedisService:65-83）；
 * 无 DB/异步/第三方；@ShopLog 非 GET 操作员日志。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceSettingSetSuccessEnvelope")
public class OrdersInvoiceSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public OrdersInvoiceSettingSetDataDoc data;

	@Schema(name = "OrdersInvoiceSettingSetData")
	public static class OrdersInvoiceSettingSetDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}