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
 * 仅 OpenAPI 文档；用户企业列表行（FrontEnterpriseListService.listUserEnterprises）。
 * employees+relatives 两表按 user 查 → 企业 id 去重（LinkedHashMap，**亲友行后写覆盖同企业员工行**）→ 企业行须 disabled=false 才入列。
 * login_account：员工 auth_type email→email/account→account/其余（含 qr_code 归一 mobile）→mobile；亲友恒 member_mobile。**DB 原样（加密列不脱敏）**。
 */
@Schema(name = "EmployeeUserEnterpriseRow", description = "用户企业行（9 固定键）")
public class EmployeeUserEnterpriseRowDoc {

	@Schema(description = "公司 id（企业行原样）", example = "11")
	public Long company_id;

	@Schema(description = "企业名", example = "示例企业")
	public String name;

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "企业编号", example = "E001")
	public String enterprise_sn;

	@Schema(description = "企业 logo（可 null）", nullable = true)
	public String logo;

	@Schema(description = "登录账号（员工按 auth_type 取 email/account/mobile；亲友恒 member_mobile；可 null）", example = "13800000000", nullable = true)
	public String login_account;

	@Schema(description = "成员禁用（0/1；员工/亲友行 disabled 归一）", example = "0")
	public Integer disabled;

	@Schema(description = "是否员工身份（0/1；同企业亲友行覆盖员工行）", example = "1")
	public Integer is_employee;

	@Schema(description = "是否亲友身份（0/1）", example = "0")
	public Integer is_relative;
}
