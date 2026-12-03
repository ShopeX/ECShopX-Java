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
 * 仅 OpenAPI 文档；导出权益成功响应（**裸 JSON，非 ApiResult 信封**，ExportDataController.exportRightData:563-573，双形态）：
 * ① RightsExportQueued（正常入队）→ {"status":true}——RightsExportService.exportRightData:42-79 →
 * enqueueRightsExport（type=rights，ASYNC Redis slow 队列 EXPORT_FILE_JOB_ORDER_LIST，filter 附 datapass_block header 原串）；
 * ② RightsExportEmptyShop（shop_id 有效但店铺会员交集为空）→ **标准 ApiResult {code:200,msg:success,data:{list:[],total_count:0}}**（空列表形态）。
 * 前置：count≤0 → 422「导出有误,暂无数据导出」。本 schema 建模入队形态；空店铺形态见 @Operation examples。
 * @Activated(routeAlias="rights.list.export")。
 */
@Schema(name = "OrdersRightsExportSuccess")
public class OrdersRightsExportSuccessDoc {

	@Schema(description = "导出任务入队标记，固定 true（**裸 JSON，无 code/msg/data 信封**；空店铺形态为 ApiResult 空列表，见 examples）", example = "true")
	public Boolean status;
}