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
 * 仅 OpenAPI 文档；导出线下转账成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<String>} 直写 {"status":true}，OfflinePaymentController.exportData:152-154）。
 * 语义：导出任务已入队（OfflinePaymentExportService.exportData:43-54 → COUNT ∈ [1,15000] →
 * OfflinePaymentExportFileJobDispatchPublisherImpl.enqueueOfflinePaymentExport，ASYNC Redis slow 队列，
 * payload {type,company_id,operator_id,filter}）。
 * 前置：count=0 → 422「导出有误,暂无数据导出」；count>15000 → 422「导出有误，最高导出15000条数据」。
 * @Activated(routeAlias="order.offline_payment.export_data")。
 */
@Schema(name = "OrdersOfflinePaymentExportSuccess")
public class OrdersOfflinePaymentExportSuccessDoc {

	@Schema(description = "导出任务入队标记，固定 true（**裸 JSON，无 code/msg/data 信封**）", example = "true")
	public Boolean status;
}