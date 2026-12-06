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
 * 仅 OpenAPI 文档；C端登录成功信封（标准 ApiResult，front MembersController.login）。
 * 证据：{@code H5LoginOrchestrator.attempt}——策略解析成功 → H5JwtIssuer.issue（HS256 JWT，claims=用户属性+注册 claims）→ data={token:"JWT 串"}；
 * **凭据被拒（resolver 返回空：UNKNOWN 策略/各策略软失败分支）→ data={token:false}（HTTP 200 软失败，Boolean 非字符串）**。
 * 策略内 ResourceException（缺少企业信息/用户名或密码错误/验证码错误等）→ 嵌入 422（见 MembersFrontLoginBizFailEnvelope）。
 * local silent 未注册 → 仍签发 token（claims.user_id null、is_new=1）。副作用：登录协议记录（appendAcceptedProtocolsIfNeeded）。
 */
@Schema(name = "MembersFrontLoginSuccessEnvelope")
public class MembersFrontLoginSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录结果")
	public MembersFrontLoginDataDoc data;

	@Schema(name = "MembersFrontLoginData")
	public static class MembersFrontLoginDataDoc {

		@Schema(description = "**双形态**：成功=HS256 JWT 字符串；凭据被拒=Boolean false（软失败，仍 HTTP 200）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMDEifQ.sig")
		public Object token;
	}
}