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
 * 仅 OpenAPI 文档；更新白名单响应行（恒 6 键）。
 * 证据：{@code MembersWhitelistUpdateDataService.toAdminRow}（:74-85）——
 * **mobile 为再加密密文**（fixedDecryptLegacyPayload 解密后再 fixedEncryptMobile 回显，与详情端点的明文不同）；
 * name 为解密明文；company_id 取 JWT；类型来自 {@code MembersWhitelist} 域。
 */
@Schema(name = "MembersWhitelistUpdateRow")
public class MembersWhitelistUpdateRowDoc {

	@Schema(description = "白名单主键 ID", example = "1")
	public Long whitelist_id;

	@Schema(description = "公司 ID（JWT）", example = "1")
	public Long company_id;

	@Schema(description = "手机号（**再加密密文**，非明文）", example = "")
	public String mobile;

	@Schema(description = "姓名（解密明文，更新后值）", example = "张三")
	public String name;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒，本次更新刷新）", example = "1700000000")
	public Long updated;
}