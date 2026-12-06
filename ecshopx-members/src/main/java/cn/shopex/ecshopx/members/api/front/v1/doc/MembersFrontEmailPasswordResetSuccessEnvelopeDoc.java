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
 * 仅 OpenAPI 文档；H5 邮箱重置密码成功信封（标准 ApiResult，front MemberEmailFrontController.resetMemberPasswordByEmailToken）。
 * 证据：密码策略 → token 校验（SHA-256、未用、未过期）→ consumeToken → 会员存在 →
 * DelegatingPasswordEncoder 加密写 members.password。data 恒 1 键 message=ok。
 * 副作用：member_password_reset_token.used_at 写入（一次性）；members.password 更新。
 */
@Schema(name = "MembersFrontEmailPasswordResetSuccessEnvelope")
public class MembersFrontEmailPasswordResetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重置结果（恒 1 键）")
	public MembersFrontEmailPasswordResetDataDoc data;

	@Schema(name = "MembersFrontEmailPasswordResetData")
	public static class MembersFrontEmailPasswordResetDataDoc {

		@Schema(description = "固定文案 ok", example = "ok")
		public String message;
	}
}
