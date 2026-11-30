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
 * 仅 OpenAPI 文档；企业员工行（EmployeeCreateService.toColumnNamesMap:387-405）。恒 15 键。
 * 类型证据：Employees 域（distributor_id/operator_id Integer，disabled Boolean，created/updated Integer，其余 Long/String）。
 */
@Schema(name = "EmployeeCreateRow", description = "企业员工行（恒 15 键）")
public class EmployeeCreateRowDoc {

	@Schema(description = "员工 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺（分销员）ID", example = "0")
	public Integer distributor_id;

	@Schema(description = "操作员 ID", example = "1")
	public Integer operator_id;

	@Schema(description = "姓名", example = "张三")
	public String name;

	@Schema(description = "手机号", nullable = true, example = "13800000000")
	public String mobile;

	@Schema(description = "账号", nullable = true, example = "zhangsan")
	public String account;

	@Schema(description = "邮箱", nullable = true, example = "zhangsan@example.com")
	public String email;

	@Schema(description = "企业 ID", example = "1")
	public Long enterprise_id;

	@Schema(description = "密码", nullable = true)
	public String auth_code;

	@Schema(description = "会员用户 ID（新增恒 0）", example = "0")
	public Long user_id;

	@Schema(description = "会员手机号", nullable = true, example = "13800000000")
	public String member_mobile;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "是否禁用", nullable = true, example = "false")
	public Boolean disabled;
}