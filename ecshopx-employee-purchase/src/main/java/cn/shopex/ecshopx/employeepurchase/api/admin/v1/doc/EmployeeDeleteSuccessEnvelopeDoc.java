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
 * 仅 OpenAPI 文档；删除企业员工成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * EmployeeController:301）。data 恒 1 键 status=true。
 * 副作用：按 company_id + employeeId 删除 employees 行；**幂等**——employeeId 空白/非正/非数字 → 无匹配仍 status:true（不报客户端错误）。
 * @Activated(routeAlias="employeepurchase.employee.delete")。
 */
@Schema(name = "EmployeeDeleteSuccessEnvelope")
public class EmployeeDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public EmployeeDeleteDataDoc data;

	@Schema(name = "EmployeeDeleteData")
	public static class EmployeeDeleteDataDoc {

		@Schema(description = "固定 true（无匹配也 true）", example = "true")
		public Boolean status;
	}
}