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
 * 仅 OpenAPI 文档；H5 重发激活邮件入参（front MemberEmailFrontController.resendActivation，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * 读取键：email（必填，trim+小写归一，InternetAddress 校验）、token/yzm（图形验证码对，sign 场景，
 * Redis 校验失败/缺失 → 422 图片验证码错误）、company_id（租户覆盖）、
 * activation_base_url（激活页 base 回退链首选项：本键 → mailSetting Redis EMAIL_ACTIVATION_H5_DOMAIN → common.h5_base_url）。
 * 另有请求头 X-Client-Device-Id（设备限流）与 X-Forwarded-For（IP 限流），见 @Operation.description。
 */
@Schema(name = "MembersFrontEmailActivationResendBody", description = "重发激活邮件入参（email/token/yzm 必填；company_id/activation_base_url 可选）")
public class MembersFrontEmailActivationResendBodyDoc {

	@Schema(description = "邮箱（必填；trim+小写归一后 InternetAddress 校验，非法 → 422 邮箱格式不正确；"
			+ "须已注册且未激活，否则 → 422 无法发送激活邮件，请确认邮箱已注册且尚未激活）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
	public String email;

	@Schema(description = "图形验证码 token（必填；sign 场景 Redis 校验，缺失/不匹配 → 422 图片验证码错误；命中删除一次性）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "img-token")
	public String token;

	@Schema(description = "图形验证码答案（必填；忽略大小写匹配；缺失/不匹配 → 422 图片验证码错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "a1b2")
	public String yzm;

	@Schema(description = "公司 ID（可选；>0 时覆盖 claims/拦截器租户；均无效 → 422 请提供激活链接中的 company_id（与邮件 URL 中一致））",
			example = "1")
	public Object company_id;

	@Schema(description = "激活页基础地址（可选；回退链：本键 → mailSetting:{companyId} 的 EMAIL_ACTIVATION_H5_DOMAIN → common.h5_base_url；"
			+ "全空 → 422 请配置激活页基础地址（activation_base_url））",
			example = "https://h5.example.com")
	public String activation_base_url;
}
