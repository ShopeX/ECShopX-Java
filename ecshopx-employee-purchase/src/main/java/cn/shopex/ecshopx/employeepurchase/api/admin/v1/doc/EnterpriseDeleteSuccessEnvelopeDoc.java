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
 * 仅 OpenAPI 文档；删企业成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * EnterpriseController:169）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code EnterpriseDeleteService.resolveForDelete}（:51-81）有员工 → 422「请先删除该企业的员工」；id 空白/非数字/不存在 → Optional.empty（不删除仍 true，幂等）；
 * {@code deleteEnterpriseAndEmailInTx}（:83-99）DELETE enterprises + enterprise_email_box。
 * @Activated(routeAlias="employeepurchase.enterprise.delete")。
 */
@Schema(name = "EnterpriseDeleteSuccessEnvelope")
public class EnterpriseDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public EnterpriseDeleteDataDoc data;

	@Schema(name = "EnterpriseDeleteData")
	public static class EnterpriseDeleteDataDoc {

		@Schema(description = "固定 true（id 无效/不存在也 true，幂等）", example = "true")
		public Boolean status;
	}
}