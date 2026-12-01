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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除线下收款账户成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * OfflineBankAccountController.delete:144-145）。data 恒 1 键 status=true（boolean；无匹配行也幂等返回 true）。
 * 证据：{@code OfflineBankAccountApplicationService.delete}（:164-179，@Transactional）：
 * id 匹配 ^-?\d+$ → eq id（溢出回退 CAST 字符串匹配），否则 CAST(id AS CHAR) 原样匹配；
 * DELETE WHERE company_id + id，无行数检查（幂等）。
 * @Activated(routeAlias="espier.offline.backaccount.delete")。
 */
@Schema(name = "EspierOfflineBankAccountDeleteSuccessEnvelope")
public class EspierOfflineBankAccountDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierOfflineBankAccountDeleteDataDoc data;

	@Schema(name = "EspierOfflineBankAccountDeleteData")
	public static class EspierOfflineBankAccountDeleteDataDoc {

		@Schema(description = "操作是否成功（固定 true；无匹配行也幂等 true）", example = "true")
		public Boolean status;
	}
}