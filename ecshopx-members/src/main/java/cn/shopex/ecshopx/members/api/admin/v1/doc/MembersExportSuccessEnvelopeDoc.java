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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出会员成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ExportDataController.exportMemberData:115-116）。data 恒 1 键 status=true（boolean；异步导出已入队）。
 * 证据：{@code AdminMemberExportDispatchService.exportMemberData}（:44-69）：组装过滤（复用批量操作 buildFilter）+
 * 供应商归属判定 + enqueueAdminMemberExport 异步导出任务 → 固定 {status:true}。
 * 副作用：异步导出任务入队（slow 队列）；@DataPass 阻断标记传入任务上下文。
 * @Activated(routeAlias="member.export")。
 */
@Schema(name = "MembersExportSuccessEnvelope")
public class MembersExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public MembersExportDataDoc data;

	@Schema(name = "MembersExportData")
	public static class MembersExportDataDoc {

		@Schema(description = "导出任务是否已受理（固定 true；异步处理）", example = "true")
		public Boolean status;
	}
}