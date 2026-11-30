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
 * 仅 OpenAPI 文档；添加企业响应行（data）。
 * 证据：{@code EnterpriseCreateService.toEnterpriseRowMap}（:500-517，14 基础键）+ create（:72-82）auth_type=email 时追加
 * relay_host/smtp_port/email_user/email_password（恒掩码 EMAIL_PASSWORD_MASK）/email_suffix（共 19 键）。
 * 注意：此处 is_employee_check_enabled 为 boolean（实体原值），与列表接口的字符串 "true"/"false" 不同。
 */
@Schema(name = "EnterpriseCreateRow")
public class EnterpriseCreateRowDoc {

	@Schema(description = "企业 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "门店 ID（0 表示商城的企业）", example = "0")
	public Integer distributor_id;

	@Schema(description = "操作员 ID", example = "1")
	public Integer operator_id;

	@Schema(description = "二维码背景图（可空）", example = "https://cdn.example.com/bg.jpg", nullable = true)
	public String qr_code_bg_image;

	@Schema(description = "是否验证员工白名单（boolean 原值）", example = "true")
	public Boolean is_employee_check_enabled;

	@Schema(description = "企业名称", example = "示例企业")
	public String name;

	@Schema(description = "企业编码", example = "ENT001")
	public String enterprise_sn;

	@Schema(description = "企业 logo（可空）", example = "https://cdn.example.com/logo.jpg", nullable = true)
	public String logo;

	@Schema(description = "登录类型（mobile/account/email/qr_code）", example = "mobile")
	public String auth_type;

	@Schema(description = "是否禁用（新建恒 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "排序值", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "SMTP 服务器主机（仅 auth_type=email 返回）", example = "smtp.example.com")
	public String relay_host;

	@Schema(description = "SMTP 端口（仅 auth_type=email 返回）", example = "465")
	public String smtp_port;

	@Schema(description = "发件邮箱用户名（仅 auth_type=email 返回）", example = "noreply@example.com")
	public String email_user;

	@Schema(description = "发件邮箱密码（仅 auth_type=email 返回；恒掩码 ******）", example = "******")
	public String email_password;

	@Schema(description = "收件邮箱后缀（仅 auth_type=email 返回）", example = "@example.com")
	public String email_suffix;
}