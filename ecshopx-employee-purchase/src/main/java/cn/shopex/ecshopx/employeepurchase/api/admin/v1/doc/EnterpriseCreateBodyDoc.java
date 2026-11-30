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
 * 仅 OpenAPI 文档；添加企业请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code EnterpriseController.create}（:118-131）→ {@code mergeInputLikeFlexibleResolver} →
 * {@code EnterpriseCreateService.create}（:50-90）/ {@code validateParams}（:341-382）/ {@code applyAuthTypeAndEmployeeCheckRules}（:414-421）/ {@code checkExist}（:423-461）。
 * name/enterprise_sn/auth_type/sort 恒必填；auth_type=email 时 relay_host/smtp_port/email_user/email_password/email_suffix 必填；
 * is_employee_check_enabled 被 auth_type 覆盖（mobile/account→true，email→false，qr_code 沿用入参）。
 * company_id/distributor_id/operator_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价。
 */
@Schema(
		name = "EnterpriseCreateBody",
		description = "添加企业请求体（name/enterprise_sn/auth_type/sort 必填；email 认证另需 5 个 SMTP 字段）")
public class EnterpriseCreateBodyDoc {

	@Schema(description = "企业名称（必填；空白 → 422「名称不能为空」；同公司重复 → 422「企业名称不能重复」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "示例企业")
	public String name;

	@Schema(description = "企业编码（必填；空白 → 422「企业编码不能为空」；同公司重复 → 422「企业编码不能重复」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "ENT001")
	public String enterprise_sn;

	@Schema(description = "登录类型（必填；mobile/account/email/qr_code；空白 → 422「登录类型不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "mobile")
	public String auth_type;

	@Schema(description = "排序值（必填；整数 0～2147483647；缺失/非整数/越界 → 422「填写的排序编号超出范围」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
	public Integer sort;

	@Schema(description = "企业 logo（可选；空白存 null）", example = "https://cdn.example.com/logo.jpg", nullable = true)
	public String logo;

	@Schema(description = "二维码背景图（可选；空白存 null）", example = "https://cdn.example.com/bg.jpg", nullable = true)
	public String qr_code_bg_image;

	@Schema(description = "是否验证员工白名单（可选；被 auth_type 覆盖：mobile/account→true，email→false，qr_code 沿用入参 \"true\"）",
			example = "true")
	public Object is_employee_check_enabled;

	@Schema(description = "SMTP 服务器主机（auth_type=email 必填；空白 → 422「SMTP服务器不能为空」）", example = "smtp.example.com")
	public String relay_host;

	@Schema(description = "SMTP 端口（auth_type=email 必填；空白 → 422「邮箱端口号不能为空」）", example = "465")
	public String smtp_port;

	@Schema(description = "发件邮箱用户名（auth_type=email 必填；空白 → 422「请填写正确的发件邮箱」）", example = "noreply@example.com")
	public String email_user;

	@Schema(description = "发件邮箱密码（auth_type=email 必填；空白 → 422「邮箱密码不能为空」；响应恒掩码）", example = "secret")
	public String email_password;

	@Schema(description = "收件邮箱后缀（auth_type=email 必填；空白 → 422「收件邮箱后缀不能为空」；同公司重复 → 422「企业收件邮箱后缀不能重复」）",
			example = "@example.com")
	public String email_suffix;
}