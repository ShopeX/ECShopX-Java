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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出企业员工信息成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * EmployeeController:808）。data 恒 1 键 status=true（boolean，异步导出受理）。
 * 证据：{@code exportFacadeService.submitExport(query, operatorId, datapassBlock)} → {@code Map.of("status", Boolean.TRUE)}。
 * 前置：countForExport ≤0 → 422「导出有误,暂无数据导出」；>15000 → 422「导出有误，最高导出15000条数据」。
 * 副作用：提交异步导出任务（非即时二进制下载；datapassBlock 真值时导出脱敏）。
 * @Activated(routeAlias="employeepurchase.employees.export")。
 */
@Schema(name = "EmployeeExportSuccessEnvelope")
public class EmployeeExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出受理结果（恒 1 键）")
	public EmployeeExportDataDoc data;

	@Schema(name = "EmployeeExportData")
	public static class EmployeeExportDataDoc {

		@Schema(description = "固定 true（异步导出已受理）", example = "true")
		public Boolean status;
	}
}