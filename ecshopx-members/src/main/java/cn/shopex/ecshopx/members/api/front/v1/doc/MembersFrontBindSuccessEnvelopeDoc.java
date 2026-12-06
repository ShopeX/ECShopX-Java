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
 * 仅 OpenAPI 文档；H5 绑定会员成功信封（标准 ApiResult，front MembersController.bindMember）。
 * 证据：{@code WxappMemberBindFacade.bindMember}——绑定/建号事务成功 → MemberAccountService.getTokenData →
 * H5JwtIssuer.issue（HS256 JWT）→ data={token:"JWT 串"}。**本端点无 token:false 软失败分支**（凭据问题一律抛
 * ResourceException → HTTP 200 嵌入 422，见 MembersFrontBindBizFailEnvelope）。
 * JWT claims（getTokenData + issue）：sub=id="{user_id}_espier_companyid_espier_{company_id}"，
 * 自定义 claims user_id/company_id/operator_type=user/unionid/openid/is_new（新建 1/已有 0）/mobile（明文手机号），
 * 注册 claims iss/jti/iat/nbf/exp（TTL=h5.jwt.ttl-minutes）。
 */
@Schema(name = "MembersFrontBindSuccessEnvelope")
public class MembersFrontBindSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "绑定结果")
	public MembersFrontBindDataDoc data;

	@Schema(name = "MembersFrontBindData")
	public static class MembersFrontBindDataDoc {

		@Schema(description = "HS256 JWT 字符串（本端点成功恒为字符串；claims 见类注释：user_id/company_id/operator_type/unionid/openid/is_new/mobile）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI5OV9lc3BpZXJfY29tcGFueWlkX2VzcGllcl8xIn0.sig")
		public String token;
	}
}
