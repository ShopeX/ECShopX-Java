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
 * 仅 OpenAPI 文档；会员任务导出成功信封（标准 ApiResult，MemberTasksController.export）。
 * data 恒 1 键 status（Boolean true，**任务已受理非已完成**）。
 * 副作用：**非 local profile → ASYNC Redis slow 队列** job:200 ExportFileJob（type=export_member_task_completion，
 * filter={task_id,datapass_block,grant_status}）；**local profile → SYNC 当前请求内同步导出**；
 * supplierId 由 supplier 操作员查有判定；结果见导出记录列表。GET 不触发 @ShopLog。
 * @Activated(routeAlias="promotions.member_task.export.get")。
 */
@Schema(name = "PromotionsMemberTaskExportSuccessEnvelope")
public class PromotionsMemberTaskExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "受理结果（恒 1 键）")
	public PromotionsMemberTaskExportDataDoc data;

	@Schema(name = "PromotionsMemberTaskExportData")
	public static class PromotionsMemberTaskExportDataDoc {

		@Schema(description = "任务已受理，恒 true（导出异步完成，见导出记录）", example = "true")
		public Boolean status;
	}
}