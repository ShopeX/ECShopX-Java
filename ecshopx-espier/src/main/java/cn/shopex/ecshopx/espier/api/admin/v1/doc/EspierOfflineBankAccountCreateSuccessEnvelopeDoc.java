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
 * 仅 OpenAPI 文档；创建线下收款账户成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * OfflineBankAccountController.create）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code OfflineBankAccountApplicationService.create}（@Transactional）：
 * is_default=1 时先清本公司现有默认账户；INSERT offline_bank_account（created/updated=Unix 秒）；
 * insert 后无 id → ResourceException「创建失败」（HTTP 200 + data.status_code=422）；
 * {@code OfflineBankAccountMultiLangWriteService.syncAfterInsert} 向多语言切片表写入 3 个语言字段行。
 * @Activated(routeAlias="espier.offline.backaccount.create")。
 */
@Schema(name = "EspierOfflineBankAccountCreateSuccessEnvelope")
public class EspierOfflineBankAccountCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierOfflineBankAccountCreateDataDoc data;

	@Schema(name = "EspierOfflineBankAccountCreateData")
	public static class EspierOfflineBankAccountCreateDataDoc {

		@Schema(description = "操作是否成功（创建成功固定 true）", example = "true")
		public Boolean status;
	}
}