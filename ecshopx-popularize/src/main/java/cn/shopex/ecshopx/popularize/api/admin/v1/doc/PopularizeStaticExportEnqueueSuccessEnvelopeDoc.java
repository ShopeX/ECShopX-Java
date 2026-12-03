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
 * 仅 OpenAPI 文档；导出推广员业绩（static）成功信封（PromoterController.exportPopularizeStatic:1247）。
 * **裸 Dingo 形状 {"data":{"status":true}}，非标准 ApiResult（无 code/msg 键）**。
 * 语义为「导出任务已入队」：ASYNC Redis "slow" 队列（EXPORT_FILE_JOB_POPULARIZE_STATIC），HTTP 不等待导出结果。
 * 异步侧（PopularizeStaticExportFileJobHandler → PopularizeStaticCsvExportService.runExport）：
 * CSV 7 列（user_id/order_id/price/rebate/brokerage_type/is_close/created；price/rebate 分转元两位，
 * is_close 仅 Boolean true → 是，created 原样字符串）；**当前实现仅按 company_id 过滤（全公司佣金明细）**，
 * distributor 参数恒 null，mobile/username/distributor_id/date_start/date_end/dIds 入 payload 但 CSV 查询未消费；
 * datapassBlock 参数未使用（不掩码）。total=0 或上传失败 → 静默无文件；成功写导出完成日志（type=popularizestatic）。
 * @Activated(routeAlias="popularize.promoter.exportPopularizeStatic")。
 */
@Schema(name = "PopularizeStaticExportEnqueueSuccessEnvelope", description = "导出任务入队成功（裸 data 信封，无 code/msg）")
public class PopularizeStaticExportEnqueueSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public PopularizeStaticExportEnqueueDataDoc data;

	@Schema(name = "PopularizeStaticExportEnqueueData")
	public static class PopularizeStaticExportEnqueueDataDoc {

		@Schema(description = "任务已入队，恒 true（不代表文件已生成）", example = "true")
		public Boolean status;
	}
}