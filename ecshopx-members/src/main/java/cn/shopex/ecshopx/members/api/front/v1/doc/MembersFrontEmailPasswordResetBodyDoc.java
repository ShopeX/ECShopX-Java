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
 * 仅 OpenAPI 文档；H5 邮箱重置密码入参（front MemberEmailFrontController.resetMemberPasswordByEmailToken，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * 读取键：token（重置邮件链接明文 token，SHA-256 查 member_password_reset_token）、
 * password（策略：≥8 位 + 字母与数字 + 非弱口令）、password_confirmation（**别名 password_confirm 回退**）、
 * company_id（租户覆盖）。
 */
@Schema(name = "MembersFrontEmailPasswordResetBody", description = "邮箱重置密码入参（token/password/确认密码必填；company_id 可选）")
public class MembersFrontEmailPasswordResetBodyDoc {

	@Schema(description = "重置 token（必填；重置邮件 URL 中的明文 token；缺失 → 422 请提供重置链接中的 token；"
			+ "SHA-256 查表，未命中/已用/过期 → 422 链接无效或已过期）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "reset-token-plain")
	public String token;

	@Schema(description = "新密码（必填；缺失 → 422 请填写邮箱与密码；策略：<8 位 → 422 密码至少 8 位；"
			+ "缺字母或数字 → 422 密码需同时包含字母与数字；弱口令（小写包含匹配）→ 422 密码过于简单，请更换）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "abc12345")
	public String password;

	@Schema(description = "确认密码（必填；缺失 → 422 请填写确认密码；与 password 不一致 → 422 两次输入的密码不一致）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "abc12345")
	public String password_confirmation;

	@Schema(description = "确认密码别名（password_confirmation 缺失时读取本键）", example = "abc12345")
	public String password_confirm;

	@Schema(description = "公司 ID（可选；>0 时覆盖 claims/拦截器租户；均无效 → 422 请提供激活链接中的 company_id（与邮件 URL 中一致））",
			example = "1")
	public Object company_id;
}
