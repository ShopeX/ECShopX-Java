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
 * 仅 OpenAPI 文档；H5 邮箱激活成功信封（标准 ApiResult，front MemberEmailFrontController.activateMemberByEmail）。
 * 证据：token 校验（SHA-256 查表、未用、未过期）→ 会员存在且未激活 → consumeToken（写 used_at）→
 * members.email_verified_at=now。data 恒 1 键 message（固定文案）。
 * 副作用：member_email_activation_token.used_at 写入（一次性）；members.email_verified_at 写入。
 */
@Schema(name = "MembersFrontEmailActivateSuccessEnvelope")
public class MembersFrontEmailActivateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "激活结果（恒 1 键）")
	public MembersFrontEmailActivateDataDoc data;

	@Schema(name = "MembersFrontEmailActivateData")
	public static class MembersFrontEmailActivateDataDoc {

		@Schema(description = "固定文案", example = "邮箱已激活，请使用密码登录")
		public String message;
	}
}
