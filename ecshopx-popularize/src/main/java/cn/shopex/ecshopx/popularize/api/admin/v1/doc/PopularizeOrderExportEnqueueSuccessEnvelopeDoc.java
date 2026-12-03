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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；入队导出推广员订单佣金 CSV 成功信封（PromoterController.exportPopularizeOrder:993）。
 * **裸 Dingo 形状 {"data":{"status":true}}，非标准 ApiResult（无 code/msg 键）**。
 * 语义为「导出任务已入队」：ASYNC Redis "slow" 队列（EXPORT_FILE_JOB_POPULARIZE_ORDER），HTTP 不等待导出结果。
 * 异步侧（PopularizeOrderExportFileJobHandler → PopularizeOrderCsvExportService.runExport）：
 * CSV 12 列（order_id/title/store_name/distributor_id/username/mobile/price/total_fee/brokerage_type/
 * commission_type/is_close/created）；**当前实现仅按 company_id + dIds 首元素过滤**，
 * mobile/username/distributor_id 字符串/date_start/date_end 入 payload 但 CSV 查询未消费；
 * title/store_name/distributor_id/username/mobile/total_fee 恒空串列；datapassBlock 参数未使用（不掩码）。
 * total=0 或上传失败 → 静默无文件；成功写导出完成日志（type=popularizeorder）。
 * @Activated(routeAlias="popularize.promoter.exportPopularizeOrder")。
 */
@Schema(name = "PopularizeOrderExportEnqueueSuccessEnvelope", description = "导出任务入队成功（裸 data 信封，无 code/msg）")
public class PopularizeOrderExportEnqueueSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public PopularizeOrderExportEnqueueDataDoc data;

	@Schema(name = "PopularizeOrderExportEnqueueData")
	public static class PopularizeOrderExportEnqueueDataDoc {

		@Schema(description = "任务已入队，恒 true（不代表文件已生成）", example = "true")
		public Boolean status;
	}
}