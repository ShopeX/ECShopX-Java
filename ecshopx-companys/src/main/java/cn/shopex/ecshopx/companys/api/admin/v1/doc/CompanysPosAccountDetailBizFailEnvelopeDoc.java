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
 * 仅 OpenAPI 文档；POS账号详情业务失败信封（HTTP 仍 200）。
 * 证据：{@code EmployeeOrchestrationSupport.requireLongClaim}（:33-39，JWT company_id/companyId
 * 缺失/不可解析 → BadRequestException「缺少企业或账号信息」，缺省 422）；
 * {@code PosStoreAccountQueryService.requireReadable}（:181-189，行不存在/跨公司 →
 * ForbiddenException「无访问权限」）与 {@code PosStoreAccountScope.assertShopAllowed}
 * （:53-60，非 admin 且门店不在 JWT distributor_ids → 同文案）；
 * ForbiddenException 经 {@code GlobalExceptionHandler.handleForbidden} + @DingoResponse →
 * HTTP 200 {data:{message,status_code:403}}。
 */
@Schema(
		name = "CompanysPosAccountDetailBizFailEnvelope",
		description = "POS账号详情业务失败（HTTP 200，data.status_code=422/403）")
public class CompanysPosAccountDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountDetailBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountDetailBizFailData")
	public static class CompanysPosAccountDetailBizFailDataDoc {

		@Schema(description = "错误文案：缺少企业或账号信息 / 无访问权限", example = "无访问权限")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：422 JWT 缺少企业/账号信息 /"
						+ " 403 账号不存在・跨公司・非 admin 门店越权（均「无访问权限」）",
				example = "403")
		public Integer status_code;
	}
}