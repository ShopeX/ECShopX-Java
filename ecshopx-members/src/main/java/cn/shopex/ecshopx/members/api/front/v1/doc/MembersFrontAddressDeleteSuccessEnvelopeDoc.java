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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 删除地址成功信封（标准 ApiResult，front MembersController.deleteAddress）。
 * 证据：deleteAddress 三条件（address_id+company+user）DELETE，rows>0 → true；删 0 行 → false（HTTP 200 软失败）。
 * data 恒 2 键：status（布尔）+ address_id（**trim 后原始字符串回显**，非 Long）。
 */
@Schema(name = "MembersFrontAddressDeleteSuccessEnvelope")
public class MembersFrontAddressDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（2 键）")
	public MembersFrontAddressDeleteDataDoc data;

	@Schema(name = "MembersFrontAddressDeleteData")
	public static class MembersFrontAddressDeleteDataDoc {

		@Schema(description = "true 已删除；false 删 0 行（查无/非本人，仍 HTTP 200）", example = "true")
		public Boolean status;

		@Schema(description = "地址 ID 回显（trim 后原始字符串）", example = "1")
		public String address_id;
	}
}