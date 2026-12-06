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
 * 仅 OpenAPI 文档；members front 真实 HTTP 403 Dingo 信封（FrontAuth 拦截器直写）。
 * JWT claims.disabled → {data:{message:该账号已被禁用.,code:403001,status_code:403}}。
 * members 无 espier Maven 依赖，本包重建（同型 EspierFrontDisabled403Envelope）。
 */
@Schema(name = "MembersFrontDisabled403Envelope")
public class MembersFrontDisabled403EnvelopeDoc {

	@Schema(description = "Dingo 403 data")
	public MembersFrontDisabledDataDoc data;

	@Schema(name = "MembersFrontDisabledData")
	public static class MembersFrontDisabledDataDoc {

		@Schema(description = "固定文案", example = "该账号已被禁用.")
		public String message;

		@Schema(description = "业务码，固定 403001", example = "403001")
		public Integer code;

		@Schema(description = "HTTP 状态码，固定 403", example = "403")
		public Integer status_code;
	}
}
