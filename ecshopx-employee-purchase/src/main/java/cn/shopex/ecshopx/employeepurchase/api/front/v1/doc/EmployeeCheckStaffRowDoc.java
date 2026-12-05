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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；非 email 分支员工行（rowToSnakeMap 18 键 + distributor_name = 19 键；name/mobile 解密明文；auth_code 原样透出）。
 */
@Schema(name = "EmployeeCheckStaffRow")
public class EmployeeCheckStaffRowDoc {

	@Schema(description = "员工行 id", example = "8")
	public Long id;

	@Schema(description = "企业（租户）id", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id", example = "1")
	public Integer distributor_id;

	@Schema(description = "操作员 id", example = "0")
	public Integer operator_id;

	@Schema(description = "姓名（**解密明文**）", example = "张三")
	public String name;

	@Schema(description = "手机号（**解密明文**）", example = "13800138000")
	public String mobile;

	@Schema(description = "账号", example = "staff01")
	public String account;

	@Schema(description = "邮箱", nullable = true)
	public String email;

	@Schema(description = "密码（**DB 原样透出**）", nullable = true)
	public String auth_code;

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "绑定会员 id（0 未绑定）", example = "0")
	public Long user_id;

	@Schema(description = "绑定会员手机号", nullable = true)
	public String member_mobile;

	@Schema(description = "创建时间（秒）", example = "1767225600")
	public Integer created;

	@Schema(description = "更新时间（秒）", example = "1767225600")
	public Integer updated;

	@Schema(description = "禁用", nullable = true)
	public Boolean disabled;

	@Schema(description = "企业编号", example = "ENT001")
	public String enterprise_sn;

	@Schema(description = "企业名", example = "示例企业")
	public String enterprise_name;

	@Schema(description = "企业认证方式", example = "mobile")
	public String auth_type;

	@Schema(description = "店铺名（distributor_id=0 → 总店名；找不到空串）", example = "示例店铺")
	public String distributor_name;
}
