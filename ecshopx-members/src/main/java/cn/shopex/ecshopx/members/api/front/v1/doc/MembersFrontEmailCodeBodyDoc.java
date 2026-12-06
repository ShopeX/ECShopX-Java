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
 * 仅 OpenAPI 文档；H5 会员邮箱验证码/激活邮件入参（front MemberEmailFrontController.sendCode，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * **purpose 双分支**：activate=激活链接邮件（email 须已注册未激活；图形码 sign 场景）；
 * login=6 位登录验证码邮件（图形码 login 场景；验证码 Redis TTL 缺省 600s）；其他/缺失 → 422 邮箱验证码用途无效。
 * 另有请求头 X-Client-Device-Id / X-Forwarded-For（限流），见 @Operation.description。
 */
@Schema(name = "MembersFrontEmailCodeBody", description = "邮箱验证码/激活邮件入参（purpose/email/token/yzm 必填；company_id/activation_base_url 可选）")
public class MembersFrontEmailCodeBodyDoc {

	@Schema(description = "用途（必填；activate=激活链接邮件 / login=登录验证码邮件；其他/缺失 → 422 邮箱验证码用途无效）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "login")
	public String purpose;

	@Schema(description = "邮箱（必填；trim+小写归一；login 分支 InternetAddress 校验（非法 → 422 邮箱格式不正确）；"
			+ "activate 分支须已注册且未激活（否则 → 422 无法发送激活邮件，请确认邮箱已注册且尚未激活））",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
	public String email;

	@Schema(description = "图形验证码 token（必填；场景随 purpose：activate→sign / login→login；Redis 校验，缺失/不匹配 → 422 图片验证码错误；命中删除一次性）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "img-token")
	public String token;

	@Schema(description = "图形验证码答案（必填；忽略大小写匹配；缺失/不匹配 → 422 图片验证码错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "a1b2")
	public String yzm;

	@Schema(description = "公司 ID（可选；>0 时覆盖 claims/拦截器租户；均无效 → 422 请提供激活链接中的 company_id（与邮件 URL 中一致））",
			example = "1")
	public Object company_id;

	@Schema(description = "激活页基础地址（仅 activate 分支读取；回退链：本键 → mailSetting:{companyId} EMAIL_ACTIVATION_H5_DOMAIN → common.h5_base_url；全空 → 422）",
			example = "https://h5.example.com")
	public String activation_base_url;
}
