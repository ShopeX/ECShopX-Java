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
 * 仅 OpenAPI 文档；POS账号调店业务失败信封（HTTP 仍 200）。
 * 证据：{@code PosStoreAccountWriteService.changeShop}（:166-175）+
 * {@code requireActive}（:177-183，离职 → 「账号已离职，无法操作」）+
 * {@code PosStoreAccountRules.requireDistributorId}（:132-149，无效 → 「请选择调入门店」）+
 * {@code requireShop}（:193-199，门店缺失 → 同文案）；
 * requireReadable/assertShopAllowed 越权 → ForbiddenException「无访问权限」→
 * handleForbidden + @DingoResponse → HTTP 200 data.status_code=403；
 * JWT company_id 缺失 → 422「缺少企业或账号信息」。
 */
@Schema(
		name = "CompanysPosAccountChangeShopBizFailEnvelope",
		description = "POS账号调店业务失败（HTTP 200，data.status_code=422/403）")
public class CompanysPosAccountChangeShopBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountChangeShopBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountChangeShopBizFailData")
	public static class CompanysPosAccountChangeShopBizFailDataDoc {

		@Schema(
				description = "错误文案：缺少企业或账号信息 / 无访问权限 / 账号已离职，无法操作 / 请选择调入门店",
				example = "请选择调入门店")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：422 JWT 缺少企业信息・离职・门店 id 无效・门店缺失 /"
						+ " 403 账号不存在・跨公司・原门店或目标门店越权（无访问权限）",
				example = "422")
		public Integer status_code;
	}
}