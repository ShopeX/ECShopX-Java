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
 * 仅 OpenAPI 文档；导出POS账号业务失败信封（HTTP 仍 200）。
 * 证据：{@code PosStoreAccountExportService.enqueue}（:50-68）：
 * 非 admin（operator_type != "admin"）→ ForbiddenException「仅超级管理员可导出账号」→
 * handleForbidden + @DingoResponse → HTTP 200 data.status_code=403；
 * JWT company_id 缺失/不可解析 → BadRequest「缺少企业或账号信息」（422）。
 */
@Schema(
		name = "CompanysPosAccountExportBizFailEnvelope",
		description = "导出POS账号业务失败（HTTP 200，data.status_code=403/422）")
public class CompanysPosAccountExportBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountExportBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountExportBizFailData")
	public static class CompanysPosAccountExportBizFailDataDoc {

		@Schema(description = "错误文案：仅超级管理员可导出账号 / 缺少企业或账号信息", example = "仅超级管理员可导出账号")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：403 非 admin 账号 / 422 JWT 缺少企业信息",
				example = "403")
		public Integer status_code;
	}
}