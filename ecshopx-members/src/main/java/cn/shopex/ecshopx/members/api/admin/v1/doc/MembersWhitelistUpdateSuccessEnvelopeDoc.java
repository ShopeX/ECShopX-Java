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
 * 仅 OpenAPI 文档；更新白名单成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MembersWhitelistController.updateData:365-366）。data 为更新后行（恒 6 键，见 MembersWhitelistUpdateRow；mobile 再加密密文）。
 * 证据：{@code MembersWhitelistUpdateDataService.updateData}（:40-72，@Transactional）——
 * path id 空 → 422「缺少id」；name trim 空白 → 422「缺少姓名」；id 非数字/查无 → 422「未查询到更新数据」；
 * UPDATE members_whitelist（name 加密 + updated）。DB 异常未捕获 → 真实 500。
 * @Activated(routeAlias="member.whitelist.update")。
 */
@Schema(name = "MembersWhitelistUpdateSuccessEnvelope")
public class MembersWhitelistUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后白名单行（恒 6 键；mobile 再加密密文，name 明文）")
	public MembersWhitelistUpdateRowDoc data;
}