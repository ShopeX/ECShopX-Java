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
 * 仅 OpenAPI 文档；H5 邮箱激活业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MemberEmailFrontController.activateMemberByEmail / resolveFrontNoAuthTenantCompanyId /
 * MemberEmailActivationService.validateToken）：
 * 请提供激活链接中的 company_id（与邮件 URL 中一致）（租户全缺）；
 * 请提供激活链接中的 token（token 缺失/空白）；
 * 激活链接无效或已过期（SHA-256 未命中/used_at 非空/expires_at 过期）；
 * 该邮箱未注册（token 对应会员行不存在）；该邮箱已激活（email_verified_at 非空）。
 * 鉴权面公开（方法级 @FrontNoAuth）：拦截器租户解析失败 → 真实 401（MembersFrontUnauthorizedDingoEnvelope）；
 * 但本端点 body company_id 可兜底，通常匿名可达。
 */
@Schema(
		name = "MembersFrontEmailActivateBizFailEnvelope",
		description = "邮箱激活业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontEmailActivateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontEmailActivateBizFailDataDoc data;

	@Schema(name = "MembersFrontEmailActivateBizFailData")
	public static class MembersFrontEmailActivateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 5 条）", example = "激活链接无效或已过期")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
