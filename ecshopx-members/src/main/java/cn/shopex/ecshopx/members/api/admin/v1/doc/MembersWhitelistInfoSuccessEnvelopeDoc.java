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
 * 仅 OpenAPI 文档；白名单详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MembersWhitelistController.getInfo:126-167，ApiResult&lt;Object&gt;）。data 为白名单行（恒 6 键，见 MembersWhitelistInfoRow）。
 * 证据：{@code MembersWhitelistGetInfoService.getInfo}（:36-59）——**query id**（path {id} 仅占位未使用）严格 Long.parseLong，
 * 非数字 → List.of()；selectOne（company_id+whitelist_id）查无 → List.of()（空形态见 MembersWhitelistInfoEmptyEnvelope，data=[]）。
 * query id 空白/"0" → 422「id必填」。本方法无其它 BadRequest/Resource 路径；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="member.whitelist.info")。
 */
@Schema(name = "MembersWhitelistInfoSuccessEnvelope")
public class MembersWhitelistInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "白名单详情行（恒 6 键；mobile/name 解密）")
	public MembersWhitelistInfoRowDoc data;
}