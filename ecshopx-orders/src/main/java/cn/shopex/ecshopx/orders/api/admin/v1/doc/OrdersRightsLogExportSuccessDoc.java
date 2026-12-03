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
 * 仅 OpenAPI 文档；导出权益核销成功响应（**裸 JSON {"status":true}，非 ApiResult 信封**，
 * ExportDataController.exportRightConsumeData:928-930）。
 * 语义：导出任务已受理（RightsConsumeLogExportService.exportRightConsumeData:55-107——
 * **local profile 同步执行**；否则 @Async("ordersRightsExportExecutor") 线程池执行，任务异常吞掉记日志不影响响应；
 * **非 Redis 队列**，区别于其他导出端点）。
 * 前置：count≤0 → 422「导出有误,暂无数据导出」；时间参数非数字 → 422「导出有误，日期时间参数有误」。
 * @Activated(routeAlias="rights.log.list.export")。
 */
@Schema(name = "OrdersRightsLogExportSuccess")
public class OrdersRightsLogExportSuccessDoc {

	@Schema(description = "导出任务受理标记，固定 true（**裸 JSON，无 code/msg/data 信封**）", example = "true")
	public Boolean status;
}