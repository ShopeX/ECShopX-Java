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
 * 仅 OpenAPI 文档；免登录企业列表行（FrontEnterpriseListService.toListRowMap，15 固定键）。
 * **C 端免登录列表不返回企业发件邮箱 SMTP 配置**（relay_host/smtp_port/email_user/password/suffix；源码注释 ECX 安全约束）。
 * distributor_name：行店铺 0 → DistributorSelfMetaService 总店名；>0 → distributorIdToName 映射（created DESC 前 pageSize 条），缺失空串。
 */
@Schema(name = "EmployeeEnterpriseListRow", description = "企业列表行（15 固定键；不含 SMTP 配置）")
public class EmployeeEnterpriseListRowDoc {

	@Schema(description = "企业 id", example = "2")
	public Long id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id（0=商城企业；DB 原样可 null）", example = "0", nullable = true)
	public Integer distributor_id;

	@Schema(description = "操作 id", example = "0")
	public Integer operator_id;

	@Schema(description = "二维码背景图（DB 原样，可 null）", nullable = true)
	public String qr_code_bg_image;

	@Schema(description = "企业名", example = "示例企业")
	public String name;

	@Schema(description = "企业编号", example = "E001")
	public String enterprise_sn;

	@Schema(description = "企业 logo（可 null）", nullable = true)
	public String logo;

	@Schema(description = "认证方式（mobile/email/account/qr_code）", example = "mobile")
	public String auth_type;

	@Schema(description = "禁用（**本列表恒 false**：SQL 过滤 disabled=false）", example = "false")
	public Boolean disabled;

	@Schema(description = "排序值", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（秒，可 null）", example = "1767139200", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（秒，可 null）", nullable = true)
	public Integer updated;

	@Schema(description = "员工审核开关（**字符串 true/false**）", example = "false")
	public String is_employee_check_enabled;

	@Schema(description = "店铺名（0→总店名；其余查 distributor 映射，缺失空串）", example = "")
	public String distributor_name;
}
