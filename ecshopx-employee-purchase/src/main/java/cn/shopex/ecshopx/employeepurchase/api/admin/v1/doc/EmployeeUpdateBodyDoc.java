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
 * 仅 OpenAPI 文档；更新企业员工请求体（{@code @FlexibleBody Map}，EmployeeController:385-400 →
 * EmployeeCreateService.updateOneBy:91-155）。5 键均可选（仅 present 且非 null 时更新对应列）：name/mobile/account/auth_code/email。
 * company_id/distributor_id/operator_id 由 JWT 注入（非用户请求体字段）。员工不存在/更新 0 行 → 422「未查询到更新数据」。
 */
@Schema(name = "EmployeeUpdateBody")
public class EmployeeUpdateBodyDoc {

	@Schema(description = "姓名（可选；present 且非 null 时更新）", nullable = true, example = "张三")
	public String name;

	@Schema(description = "手机号（可选）", nullable = true, example = "13800000000")
	public String mobile;

	@Schema(description = "账号（可选）", nullable = true, example = "zhangsan")
	public String account;

	@Schema(description = "密码（可选）", nullable = true, example = "******")
	public String auth_code;

	@Schema(description = "邮箱（可选）", nullable = true, example = "zhangsan@example.com")
	public String email;
}