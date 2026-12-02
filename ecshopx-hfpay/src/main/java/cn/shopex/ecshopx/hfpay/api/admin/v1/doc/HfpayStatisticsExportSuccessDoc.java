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
 * 仅 OpenAPI 文档；导出报表成功响应（**非标准 ApiResult**，HfpayStatisticsController.exportData）。
 * 证据：方法直接返回 {@code Map.of("data", Map.of("status", true))} 形态 → 恒 {"data":{"status":true}}，**无 code/msg 键**。
 * status=true 表示导出任务已派发，文件异步生成。
 * 副作用：{@code HfpayTradeRecordExportFileJobDispatchPublisherImpl} → DispatchFacade.dispatchJob(EXPORT_FILE_JOB,
 * {type=TYPE_HFPAY_TRADE_RECORD,company_id,operator_id,filter={company_id,start_date,end_date[,distributor_id]}},
 * local profile SYNC，否则 ASYNC/REDIS/slow 队列/平台默认重试)；无同步写库；GET 不触发 @ShopLog 写入。
 */
@Schema(name = "HfpayStatisticsExportSuccess", description = "导出任务受理成功（恒 {data:{status:true}}，无 code/msg）")
public class HfpayStatisticsExportSuccessDoc {

	@Schema(description = "受理结果")
	public HfpayStatisticsExportDataDoc data;

	@Schema(name = "HfpayStatisticsExportData")
	public static class HfpayStatisticsExportDataDoc {

		@Schema(description = "固定 true（任务已派发，文件异步生成）", example = "true")
		public Boolean status;
	}
}