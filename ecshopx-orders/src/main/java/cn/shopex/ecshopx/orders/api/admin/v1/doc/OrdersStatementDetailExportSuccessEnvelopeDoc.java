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
 * 仅 OpenAPI 文档；导出结算明细成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，StatementsController.exportDetail）。
 * data 恒 1 键 status（布尔，固定 true；**无 count 闸门，0 条也入队成功**）。
 * 副作用：结算单 merchant_type 查询 + 供应商 lookup + 导出任务入队（EXPORT_FILE_JOB_STATEMENTS_DETAIL，
 * **local profile SYNC 同步执行；否则 ASYNC Redis slow 队列**）。@Activated(routeAlias="statement.detail.export")。
 */
@Schema(name = "OrdersStatementDetailExportSuccessEnvelope")
public class OrdersStatementDetailExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出受理结果（恒 1 键）")
	public OrdersStatementDetailExportDataDoc data;

	@Schema(name = "OrdersStatementDetailExportData")
	public static class OrdersStatementDetailExportDataDoc {

		@Schema(description = "固定布尔 true（导出任务已入队）", example = "true")
		public Boolean status;
	}
}