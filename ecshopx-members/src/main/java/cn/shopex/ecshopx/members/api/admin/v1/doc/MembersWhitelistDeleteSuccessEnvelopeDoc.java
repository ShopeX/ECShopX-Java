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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除白名单成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * MembersWhitelistController.deleteData:243-270）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code MembersWhitelistDeleteDataService.deleteData}（:38-55，@Transactional）——path id trim 空白 → 422「缺少id」；
 * LeadingNumberParser.parseAsLong（前导数字；无数字 → 0）；DELETE members_whitelist（company_id+whitelist_id）；
 * **无存在性检查 → 查无亦幂等成功**。DB 异常未捕获 → 真实 500。
 * 本方法**无 @Activated**。
 */
@Schema(name = "MembersWhitelistDeleteSuccessEnvelope")
public class MembersWhitelistDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MembersWhitelistDeleteDataDoc data;

	@Schema(name = "MembersWhitelistDeleteData")
	public static class MembersWhitelistDeleteDataDoc {

		@Schema(description = "删除状态（固定布尔 true；记录不存在亦幂等返回 true）", example = "true")
		public Boolean status;
	}
}