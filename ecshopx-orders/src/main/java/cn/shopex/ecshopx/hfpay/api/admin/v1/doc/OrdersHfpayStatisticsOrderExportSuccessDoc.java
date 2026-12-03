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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分账统计导出报表成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<Map>} 直写 {data:{status:true}}，HfpayStatisticsOrderRecordController.orderExportData:236-240）。
 * 语义：导出任务已派发（HfpayOrderRecordExportFileJobDispatchPublisher.publish，异步 dispatch 总线）。
 * 过滤快照：company_id + start_date/end_date（必填，ISO 日期 Asia/Shanghai 日起止秒）+ 条件 distributor_id/order_id/
 * app_pay_type/profitsharing_status/order_status（HfpayOrderRecordQuerySupport 归一）。
 * 副作用：异步导出任务派发；无同步 DB 写；GET 不触发 @ShopLog。
 * @Activated(routeAlias="hfpay.statistics.orderExportData")。
 */
@Schema(name = "OrdersHfpayStatisticsOrderExportSuccess")
public class OrdersHfpayStatisticsOrderExportSuccessDoc {

	@Schema(description = "导出任务受理结果（恒 1 键）")
	public OrdersHfpayStatisticsOrderExportDataDoc data;

	@Schema(name = "OrdersHfpayStatisticsOrderExportData")
	public static class OrdersHfpayStatisticsOrderExportDataDoc {

		@Schema(description = "导出任务派发标记，固定 true（**裸 JSON，无 code/msg 信封**）", example = "true")
		public Boolean status;
	}
}