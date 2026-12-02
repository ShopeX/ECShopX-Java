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
 * 仅 OpenAPI 文档；白名单详情行（恒 6 键）。
 * 证据：{@code MembersWhitelistGetInfoService.getInfo}（:36-59）——selectOne（company_id+whitelist_id）命中逐键写入；
 * mobile/name 经 {@code LegacyFixedMobileEncrypt.fixedDecryptLegacyPayload} 解密；类型来自 {@code MembersWhitelist} 域。
 */
@Schema(name = "MembersWhitelistInfoRow")
public class MembersWhitelistInfoRowDoc {

	@Schema(description = "白名单主键 ID", example = "1")
	public Long whitelist_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "手机号（解密原值）", example = "13800138000")
	public String mobile;

	@Schema(description = "名称（解密原值）", example = "张三")
	public String name;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;
}