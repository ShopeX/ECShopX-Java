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
 * 仅 OpenAPI 文档；企业列表行（list 元素）。
 * 证据：{@code EnterpriseListService.toListRowMap}（:180-225，20 键）；列类型取自 {@code Enterprises} 域 @MpField columnType。
 * disabled 归一 boolean；is_employee_check_enabled 归一字符串 "true"/"false"；email_* 仅 auth_type=email 时取发件邮箱（否则空串），
 * email_password 列表恒掩码（EMAIL_PASSWORD_MASK）或空串；distributor_name 按门店 ID lookup（0 取商城自身名）。
 */
@Schema(name = "EnterpriseListRow")
public class EnterpriseListRowDoc {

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

	@Schema(description = "企业名称", example = "示例企业")
	public String name;

	@Schema(description = "企业编码", example = "ENT001")
	public String enterprise_sn;

	@Schema(description = "企业 logo（可空）", example = "https://cdn.example.com/logo.jpg", nullable = true)
	public String logo;

	@Schema(description = "登录类型（mobile/account/email/qr_code）", example = "mobile")
	public String auth_type;

	@Schema(description = "是否禁用（归一 boolean）", example = "false")
	public Boolean disabled;

	@Schema(description = "排序值", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可空）", example = "1700000000", nullable = true)
	public Integer updated;

	@Schema(description = "是否验证员工白名单（归一字符串 \"true\"/\"false\"）", example = "false")
	public String is_employee_check_enabled;

	@Schema(description = "SMTP 服务器主机（仅 auth_type=email 取发件邮箱，否则空串）", example = "smtp.example.com")
	public String relay_host;

	@Schema(description = "SMTP 端口（仅 email 认证，否则空串）", example = "465")
	public String smtp_port;

	@Schema(description = "SMTP 用户名（仅 email 认证，否则空串）", example = "noreply@example.com")
	public String email_user;

	@Schema(description = "SMTP 密码（列表恒掩码或空串，不返回明文）", example = "******")
	public String email_password;

	@Schema(description = "员工收件邮箱后缀（仅 email 认证，否则空串）", example = "@example.com")
	public String email_suffix;

	@Schema(description = "门店名称（distributor_id=0 取商城自身名；否则按门店 ID lookup，缺省空串）", example = "示例门店")
	public String distributor_name;
}