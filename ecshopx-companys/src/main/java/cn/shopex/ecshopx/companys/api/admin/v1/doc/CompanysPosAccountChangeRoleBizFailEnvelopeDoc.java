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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；变更POS账号角色业务失败信封（HTTP 仍 200）。
 * 证据：{@code PosStoreAccountWriteService.requireActive}（:177-183，离职 →
 * BadRequest「账号已离职，无法操作」）、{@code PosStoreAccountRules.requireRole}
 * （:95-101，非法/缺失 → 「请选择新角色」）、{@code requireShop}（:193-199，门店缺失 →
 * 「请选择调入门店」）；requireReadable 越权 → ForbiddenException「无访问权限」→
 * handleForbidden + @DingoResponse → HTTP 200 data.status_code=403；
 * JWT company_id 缺失 → 422「缺少企业或账号信息」。
 */
@Schema(
		name = "CompanysPosAccountChangeRoleBizFailEnvelope",
		description = "变更POS账号角色业务失败（HTTP 200，data.status_code=422/403）")
public class CompanysPosAccountChangeRoleBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountChangeRoleBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountChangeRoleBizFailData")
	public static class CompanysPosAccountChangeRoleBizFailDataDoc {

		@Schema(
				description = "错误文案：缺少企业或账号信息 / 无访问权限 / 账号已离职，无法操作 / 请选择新角色 /"
						+ " 请选择调入门店",
				example = "请选择新角色")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：422 JWT 缺少企业信息・离职・角色非法・门店缺失 /"
						+ " 403 账号不存在・跨公司・门店越权（无访问权限）",
				example = "422")
		public Integer status_code;
	}
}