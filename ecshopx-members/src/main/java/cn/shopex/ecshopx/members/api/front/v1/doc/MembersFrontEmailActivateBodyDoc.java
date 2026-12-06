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
 * 仅 OpenAPI 文档；H5 邮箱激活入参（front MemberEmailFrontController.activateMemberByEmail，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin（H5LoginRequestAssembler.merge）。
 * 读取键：token（必填，激活邮件链接中的明文 token，服务端 SHA-256 后查 member_email_activation_token）、
 * company_id（租户解析：claims → 请求属性 → **body/query 覆盖优先**；均无效 → 422 请提供激活链接中的 company_id）。
 */
@Schema(name = "MembersFrontEmailActivateBody", description = "邮箱激活入参（token 必填；company_id 可覆盖租户）")
public class MembersFrontEmailActivateBodyDoc {

	@Schema(description = "激活 token（必填；激活邮件 URL 中的明文 token；缺失 → 422 请提供激活链接中的 token；"
			+ "SHA-256 查表，未命中/已用/过期 → 422 激活链接无效或已过期）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "act-token-plain")
	public String token;

	@Schema(description = "公司 ID（可选；>0 时**覆盖** claims/拦截器租户（与邮件 URL 中一致）；均无效 → 422 请提供激活链接中的 company_id（与邮件 URL 中一致））",
			example = "1")
	public Object company_id;
}
