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
 * 仅 OpenAPI 文档；更新线下收款账户成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * OfflineBankAccountController.update）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code OfflineBankAccountApplicationService.update}（**无 @Transactional**）：
 * is_default=1 时先清本公司现有默认账户（先于 id/行校验，失败不回滚该清除）；
 * id 缺失/无匹配行/updateById affected=0 → ResourceException「未查询到更新数据」（HTTP 200 + data.status_code=422）；
 * UPDATE 四个银行字段 + pic/remark/is_default + updated=Unix 秒（created 不变）；
 * {@code OfflineBankAccountMultiLangWriteService.syncAfterUpdate} 对多语言切片 3 个语言字段行 upsert（UPDATE 无行则 INSERT）。
 * @Activated(routeAlias="espier.offline.backaccount.update")。
 */
@Schema(name = "EspierOfflineBankAccountUpdateSuccessEnvelope")
public class EspierOfflineBankAccountUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierOfflineBankAccountUpdateDataDoc data;

	@Schema(name = "EspierOfflineBankAccountUpdateData")
	public static class EspierOfflineBankAccountUpdateDataDoc {

		@Schema(description = "操作是否成功（更新成功固定 true）", example = "true")
		public Boolean status;
	}
}