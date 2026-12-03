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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员任务完成概览导出成功信封（标准 ApiResult，MemberTasksController.exportOverview）。
 * data 恒 1 键 status=true（任务已受理非已完成）。
 * 副作用：先按同筛选调 list(page=1,pageSize=1) **预校验筛选参数**（非法 → 同列表 422）；
 * **非 local profile → ASYNC Redis slow 队列** job:200 ExportFileJob（type=export_member_task_overview，filter=列表筛选原值 + datapass_block）；
 * **local profile → SYNC**；supplierId 由 supplier 操作员查有判定；结果见导出记录列表。GET 不触发 @ShopLog。
 * @Activated(routeAlias="promotions.member_task.export_overview.get")。
 */
@Schema(name = "PromotionsMemberTaskExportOverviewSuccessEnvelope")
public class PromotionsMemberTaskExportOverviewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "受理结果（恒 1 键）")
	public PromotionsMemberTaskExportSuccessEnvelopeDoc.PromotionsMemberTaskExportDataDoc data;
}