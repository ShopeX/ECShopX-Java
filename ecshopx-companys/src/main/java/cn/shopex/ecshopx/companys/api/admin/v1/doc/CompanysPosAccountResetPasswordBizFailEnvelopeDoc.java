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
 * 仅 OpenAPI 文档；重置POS账号密码业务失败信封（HTTP 仍 200）。
 * 证据：{@code PosStoreAccountPasswordService.requireWritable}（:69-80）：
 * 行不存在/跨公司/门店越权 → ForbiddenException「无访问权限」（handleForbidden + @DingoResponse →
 * HTTP 200 data.status_code=403）；离职 → BadRequest「账号已离职，无法重置密码」（422）；
 * JWT company_id 缺失 → 422「缺少企业或账号信息」；
 * {@code generateEncrypted}（:56-63）生成/加密 RuntimeException → 422「密码生成失败请重试」。
 */
@Schema(
		name = "CompanysPosAccountResetPasswordBizFailEnvelope",
		description = "重置POS账号密码业务失败（HTTP 200，data.status_code=422/403）")
public class CompanysPosAccountResetPasswordBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountResetPasswordBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountResetPasswordBizFailData")
	public static class CompanysPosAccountResetPasswordBizFailDataDoc {

		@Schema(
				description = "错误文案：缺少企业或账号信息 / 无访问权限 / 账号已离职，无法重置密码 / 密码生成失败请重试",
				example = "账号已离职，无法重置密码")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：422 JWT 缺少企业信息・离职・密码生成失败 /"
						+ " 403 账号不存在・跨公司・门店越权（无访问权限）",
				example = "422")
		public Integer status_code;
	}
}