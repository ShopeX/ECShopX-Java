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
 * 仅 OpenAPI 文档；导出订单成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<String>} 直写 {data:{status:true}}，ExportDataController.exportOrderData:149-154）。
 * 语义：导出任务已入队（OrderExportService.exportOrderData:49-117 → OrderListExportFileJobDispatchPublisherImpl.enqueueOrderListExport，
 * ASYNC Redis slow 队列 EXPORT_FILE_JOB_ORDER_LIST，payload {type,company_id,operator_id,filter}）。
 * 前置：order_type ∈ normal/service/supplier_order（否则 422「无此类型订单！」）；count>0（否则 422「导出有误,暂无数据导出」）；
 * dada_ 前缀状态先解析达达订单 ID 集合（空 → 422 暂无数据；supplier_order 不支持 → 422 无此类型订单）。
 * @Activated(routeAlias="order.list.export")。
 */
@Schema(name = "OrdersOrderExportSuccess")
public class OrdersOrderExportSuccessDoc {

	@Schema(description = "导出任务受理结果（恒 1 键）")
	public OrdersOrderExportDataDoc data;

	@Schema(name = "OrdersOrderExportData")
	public static class OrdersOrderExportDataDoc {

		@Schema(description = "导出任务入队标记，固定 true（**裸 JSON，无 code/msg 信封**）", example = "true")
		public Boolean status;
	}
}