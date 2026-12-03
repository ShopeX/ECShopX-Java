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
 * 仅 OpenAPI 文档；财务销售报表导出成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<String>} 直写 {@code objectMapper.writeValueAsString(Map.of("status",true))}，
 * ExportDataController.exportSalesreportData:357-362）。恒 1 键 status（布尔，固定 true）。
 * 语义：导出任务已受理（FinancialSalesreportExportService.exportSalesreportData:58-138）——
 * 过滤 delivery_status=DONE + 可选 order_id/brand/main_category（item_id 约束解析）/下单・发货时间范围
 * （缺省近 30 天 Asia/Shanghai；跨度上限 3 个月=93 天）；count>0 后派发导出任务：
 * local profile 同步执行 FileJobHandler，否则 executeAsync 异步执行（异常吞掉记日志，不影响本响应）。
 * 副作用：SELECT count orders_normal_items + 异步导出文件任务；GET 不触发 @ShopLog。
 * @Activated(routeAlias="financial.salesreport.export")。
 */
@Schema(name = "OrdersFinancialSalesreportSuccess")
public class OrdersFinancialSalesreportSuccessDoc {

	@Schema(description = "导出任务受理标记，固定 true（**裸 JSON，无 code/msg/data 信封**）", example = "true")
	public Boolean status;
}