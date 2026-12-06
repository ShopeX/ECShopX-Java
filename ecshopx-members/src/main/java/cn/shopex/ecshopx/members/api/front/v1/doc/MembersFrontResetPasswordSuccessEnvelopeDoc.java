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
 * 仅 OpenAPI 文档；H5 手机重置密码成功信封（标准 ApiResult，front MembersController.resetMemberPassword）。
 * 证据：{@code MemberAccountService.resetMemberPassword}——密码加密更新 → getMemberInfo 重读 →
 * data=47 键会员行（MembersFrontResetPasswordData；updated 覆写重置时间）。
 * 副作用：members.password/updated 更新（事务）；短信码命中删除。
 */
@Schema(name = "MembersFrontResetPasswordSuccessEnvelope")
public class MembersFrontResetPasswordSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重置后会员行（47 键）")
	public MembersFrontResetPasswordDataDoc data;
}
