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
 * 仅 OpenAPI 文档；添加企业成功信封（**标准 ApiResult**，{@code ApiResult.ok(toEnterpriseRowMap(entity)[+email])}，
 * EnterpriseController:129-130）。data 即新增企业行（14 基础键；auth_type=email 时另含 5 个 SMTP 键，共 19 键）。
 * 证据：{@code EnterpriseCreateService.create}（:67-84）insert entity → toEnterpriseRowMap；email 认证追加 relay_host/smtp_port/email_user/email_password（掩码）/email_suffix。
 * 副作用（@Transactional）：INSERT employee_purchase_enterprises +（email 认证）INSERT employee_purchase_enterprise_email_box。
 * @Activated(routeAlias="employeepurchase.enterprise.add")。
 */
@Schema(name = "EnterpriseCreateSuccessEnvelope")
public class EnterpriseCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增企业行（14 基础键；email 认证另含 5 SMTP 键）")
	public EnterpriseCreateRowDoc data;
}