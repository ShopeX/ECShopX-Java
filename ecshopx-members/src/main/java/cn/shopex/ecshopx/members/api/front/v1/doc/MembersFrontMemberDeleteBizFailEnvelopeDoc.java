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
 * 仅 OpenAPI 文档；H5 会员注销事务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code WxappMemberDeleteMemberService.deleteMembersInTx}——内部非 Resource 异常统一转「注销失败」；
 * ResourceException 原样透传（第三方解绑等文案）。会话缺陷（company/user_id/手机号全缺）→ UnauthorizedException「未登录」→ 真实 401 Dingo 401001。
 */
@Schema(
		name = "MembersFrontMemberDeleteBizFailEnvelope",
		description = "会员注销事务失败包装信封（HTTP 200，data.status_code=422）")
public class MembersFrontMemberDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMemberDeleteBizFailDataDoc data;

	@Schema(name = "MembersFrontMemberDeleteBizFailData")
	public static class MembersFrontMemberDeleteBizFailDataDoc {

		@Schema(description = "错误文案（注销失败 / 第三方解绑 Resource 原文）", example = "注销失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}