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
 * 仅 OpenAPI 文档；导出推广员业绩成功信封（PromoterController.exportPromoterList:759）。
 * **裸 Dingo 形状 {"data":{"status":true}}，非标准 ApiResult（无 code/msg 键）**。
 * 语义为「导出任务已入队」：ASYNC Redis "slow" 队列（EXPORT_FILE_JOB_POPULARIZE_PROMOTER_LIST，
 * DispatchCore.dispatch ASYNC 分支恒 enqueue，无本地同步执行）；HTTP 响应不等待导出结果。
 * 异步侧（PromoterExportFileJobHandler → PopularizePromoterCsvExportService.runExport）：
 * 按 company_id+mobile/username 过滤分页 500 拉推广员列表 + 佣金统计合并 → CSV 上传 →
 * 导出完成日志（type=popularize）；total=0 或上传失败 → 静默无文件（入队响应不变）。
 * @Activated(routeAlias="popularize.promoter.export")。
 */
@Schema(name = "PopularizePromoterExportSuccessEnvelope", description = "导出任务入队成功（裸 data 信封，无 code/msg）")
public class PopularizePromoterExportSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterExportDataDoc data;

	@Schema(name = "PopularizePromoterExportData")
	public static class PopularizePromoterExportDataDoc {

		@Schema(description = "任务已入队，恒 true（不代表文件已生成）", example = "true")
		public Boolean status;
	}
}