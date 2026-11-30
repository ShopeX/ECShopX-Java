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
 * 仅 OpenAPI 文档；更新企业员工成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * EmployeeController:399）。data 即更新后的员工行（复用 EmployeeCreateRow，15 键）。
 * 副作用：按 company_id + employeeId 更新 employees 行（name/mobile/account/auth_code/email）。@Activated(routeAlias="employeepurchase.employee.update")。
 */
@Schema(name = "EmployeeUpdateSuccessEnvelope")
public class EmployeeUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的员工行（15 键）")
	public EmployeeCreateRowDoc data;
}