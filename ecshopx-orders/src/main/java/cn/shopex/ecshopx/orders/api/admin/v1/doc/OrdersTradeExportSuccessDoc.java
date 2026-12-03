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
 * 仅 OpenAPI 文档；导出交易单成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<String>} 直写 {data:{status:true}}，ExportDataController.exportTradeData:907-912）。
 * 语义：导出任务已受理（TradeExportService.exportTradeData:51-74）——count>0 才受理（否则 422「导出有误,暂无数据导出」）；
 * **local profile 同步执行 TradeExportFileJobHandler；否则 @Async ordersOrderExportDataExecutor 线程池
 * （任务异常吞掉记日志不影响响应；非 Redis 队列）**。
 * @DataPass 注解在方法上，但过滤器仅读 **header x-datapass-block**（原串入 filter 透传导出文件脱敏）。
 * @Activated(routeAlias="trades.list.export")。
 */
@Schema(name = "OrdersTradeExportSuccess")
public class OrdersTradeExportSuccessDoc {

	@Schema(description = "导出任务受理结果（恒 1 键）")
	public OrdersTradeExportDataDoc data;

	@Schema(name = "OrdersTradeExportData")
	public static class OrdersTradeExportDataDoc {

		@Schema(description = "导出任务受理标记，固定 true（**裸 JSON，无 code/msg 信封**）", example = "true")
		public Boolean status;
	}
}