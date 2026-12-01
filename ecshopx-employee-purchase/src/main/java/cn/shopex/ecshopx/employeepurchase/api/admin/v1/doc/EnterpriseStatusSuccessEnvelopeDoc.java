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
 * 仅 OpenAPI 文档；更新企业状态成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * EnterpriseController:1039-1040）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code EnterpriseCreateService.updateStatus}（:323-333）UPDATE disabled/updated（rows==0 → 422「未查询到更新数据」）；控制器固定 status:true。
 * 副作用：UPDATE employee_purchase_enterprises.disabled/updated。@Activated(routeAlias="employeepurchase.enterprise.status.update")。
 */
@Schema(name = "EnterpriseStatusSuccessEnvelope")
public class EnterpriseStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public EnterpriseStatusDataDoc data;

	@Schema(name = "EnterpriseStatusData")
	public static class EnterpriseStatusDataDoc {

		@Schema(description = "固定 true（状态更新完成）", example = "true")
		public Boolean status;
	}
}