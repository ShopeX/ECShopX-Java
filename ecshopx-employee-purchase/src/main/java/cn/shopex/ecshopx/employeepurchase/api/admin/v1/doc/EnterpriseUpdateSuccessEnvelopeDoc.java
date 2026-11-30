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
 * 仅 OpenAPI 文档；更新企业成功信封（**标准 ApiResult**，{@code ApiResult.ok(toEnterpriseRowMap(entity)[+email])}，
 * EnterpriseController:152-153）。data 即更新后企业行（14 基础键；auth_type=email 时另含 5 SMTP 键，共 19 键，复用 {@link EnterpriseCreateRowDoc}）。
 * 证据：{@code EnterpriseCreateService.updateEnterprise}（:210-223）update → toEnterpriseRowMap；email 认证 saveRelEmailBox 追加 5 键（email_password 恒掩码）。
 * 副作用（@Transactional）：UPDATE employee_purchase_enterprises +（email）saveRelEmailBox（INSERT/UPDATE enterprise_email_box）。
 * @Activated(routeAlias="employeepurchase.enterprise.update")。
 */
@Schema(name = "EnterpriseUpdateSuccessEnvelope")
public class EnterpriseUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后企业行（14 基础键；email 认证另含 5 SMTP 键）")
	public EnterpriseCreateRowDoc data;
}