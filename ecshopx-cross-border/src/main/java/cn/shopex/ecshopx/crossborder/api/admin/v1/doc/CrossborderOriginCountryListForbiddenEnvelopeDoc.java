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

package cn.shopex.ecshopx.crossborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取产地国列表 ForbiddenException 信封（HTTP 仍 200，嵌入 403）。
 * 证据：{@code CompanysActivationService.assertShopOperatorCompanyActive}（:83-91，公司不存在/禁用 →
 * 「未激活或者被禁止登入」）与 {@code CrossBorderShopRoutePermissionService.assertRouteAllowed}
 * （:77-113，staff 无角色 → 「帐号没有绑定角色，请联系管理员添加」；菜单无权限 → 「您没有此操作的权限」）；
 * ForbiddenException 经 {@code GlobalExceptionHandler.handleForbidden} + 类级 @DingoResponse →
 * dingoStyleError → HTTP 200 {data:{message,status_code:403}}。
 * 豁免：source=salesperson_workwechat；check-superadmin-permission=false（缺省）时 admin/空 operator_type。
 */
@Schema(
		name = "CrossborderOriginCountryListForbiddenEnvelope",
		description = "公司未激活/禁用或路由无权限（HTTP 200，data.status_code=403）")
public class CrossborderOriginCountryListForbiddenEnvelopeDoc {

	@Schema(description = "错误详情")
	public CrossborderOriginCountryListForbiddenDataDoc data;

	@Schema(name = "CrossborderOriginCountryListForbiddenData")
	public static class CrossborderOriginCountryListForbiddenDataDoc {

		@Schema(
				description = "错误文案：未激活或者被禁止登入 / 帐号没有绑定角色，请联系管理员添加 / 您没有此操作的权限",
				example = "您没有此操作的权限")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}