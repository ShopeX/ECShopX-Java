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
import java.util.List;

/**
 * 仅 OpenAPI 文档；白名单详情空形态信封（标准 ApiResult，**HTTP 200 成功**）。
 * 证据：{@code MembersWhitelistGetInfoService.getInfo}（:38-50）——query id 严格 Long.parseLong 非数字 → List.of()；
 * selectOne（company_id+whitelist_id）查无（含他公司）→ List.of() → data 恒 []（不报错）。
 */
@Schema(name = "MembersWhitelistInfoEmptyEnvelope", description = "详情空形态（query id 非数字/查无/他公司；data 恒 []）")
public class MembersWhitelistInfoEmptyEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 []（空数组，非 null）", example = "[]")
	public List<Object> data;
}