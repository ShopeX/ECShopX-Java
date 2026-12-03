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
 * 仅 OpenAPI 文档；导出发票成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<String>} 直写 {data:{status:true}}，ExportDataController.exportInvoiceData:184-189）。
 * 语义：导出任务已入队（InvoiceExportService.exportInvoiceData:48-81 →
 * OrderListExportFileJobDispatchPublisher.enqueueInvoiceExport，异步 dispatch）。
 * 前置：order_type 必须 normal/supplier_order（否则 422「无此类型订单！」）；count>0（否则 422「导出有误,暂无数据导出」）；
 * 固定 invoice_status ∈ pending/success/inProgress/waste/failed（INVOICE_STATUS_EXPORT:36-37）。
 * 副作用：SELECT count（normal/supplier 订单）+ 导购手机号 lookup + 异步导出任务入队；GET 不触发 @ShopLog。
 * @Activated(routeAlias="invoice.list.export")。
 */
@Schema(name = "OrdersInvoiceExportSuccess")
public class OrdersInvoiceExportSuccessDoc {

	@Schema(description = "导出任务受理结果（恒 1 键）")
	public OrdersInvoiceExportDataDoc data;

	@Schema(name = "OrdersInvoiceExportData")
	public static class OrdersInvoiceExportDataDoc {

		@Schema(description = "导出任务入队标记，固定 true（**裸 JSON，无 code/msg 信封**）", example = "true")
		public Boolean status;
	}
}