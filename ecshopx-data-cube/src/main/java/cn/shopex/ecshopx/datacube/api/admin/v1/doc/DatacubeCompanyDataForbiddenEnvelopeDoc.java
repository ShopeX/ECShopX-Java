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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；ForbiddenException 嵌入 403 信封（HTTP 仍 200），类级 @DingoResponse resource=DINGO：
 * {@code GlobalExceptionHandler.handleForbidden} → {@code dingoStyleError(message, 403)} →
 * {@code {"data":{message,status_code=403}}}（无 code 键）。
 * 来源：company_id 缺失/≤0 →「未激活」（CompanyDataController:78/82）；
 * 公司未激活/禁用 →「未激活或者被禁止登入」（CompanysActivationService）；
 * 路由权限 →「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」（DatacubeShopRoutePermissionService）。
 */
@Schema(
		name = "DatacubeCompanyDataForbiddenEnvelope",
		description = "越权/未激活（HTTP 200，data.status_code=403，无 code 键）")
public class DatacubeCompanyDataForbiddenEnvelopeDoc {

	@Schema(description = "错误详情")
	public DatacubeCompanyDataForbiddenDataDoc data;

	@Schema(name = "DatacubeCompanyDataForbiddenData")
	public static class DatacubeCompanyDataForbiddenDataDoc {

		@Schema(
				description = "错误文案：未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加",
				example = "您没有此操作的权限")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}