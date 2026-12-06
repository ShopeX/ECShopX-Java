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
 * 仅 OpenAPI 文档；H5 邮箱注册入参（front MemberEmailFrontController.registerByEmail，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * 控制器读取：email/password（必填）、password_confirmation（别名 password_confirm 回退）、token/yzm（图形码 sign 场景）、company_id。
 * 服务读取（MemberEmailRegisterService.buildCreateParams）：wxa_appid/authorizer_appid/sex/username/avatar/
 * inviter_id/source_from/source_id/monitor_id/activation_base_url（**第三回退**：mailSetting → common.h5_base_url → 本键）。
 * api_from/unionid/open_id 由 claims 覆写（body 传值无效）；client_ip/device_id 由服务端注入。
 * 手机号为合成占位（10 开头 11 位随机，唯一性重试 ≤80 次）。
 */
@Schema(name = "MembersFrontEmailRegisterBody", description = "邮箱注册入参（email/password/确认密码/图形码必填；资料与来源键可选）")
public class MembersFrontEmailRegisterBodyDoc {

	@Schema(description = "邮箱（必填；缺失 → 422 请填写邮箱与密码；trim+小写归一；查重命中 → 422 该邮箱已注册）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
	public String email;

	@Schema(description = "密码（必填；策略：<8 位 → 422 密码至少 8 位；缺字母或数字 → 422 密码需同时包含字母与数字；弱口令 → 422 密码过于简单，请更换）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "abc12345")
	public String password;

	@Schema(description = "确认密码（必填；缺失 → 422 请填写确认密码；与 password 不一致 → 422 两次输入的密码不一致）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "abc12345")
	public String password_confirmation;

	@Schema(description = "确认密码别名（password_confirmation 缺失时读取本键）", example = "abc12345")
	public String password_confirm;

	@Schema(description = "图形验证码 token（必填；sign 场景；缺失 → 422 请输入图片验证码token）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "img-token")
	public String token;

	@Schema(description = "图形验证码答案（必填；缺失 → 422 请输入图片验证码；不匹配 → 422 图片验证码错误；命中删除一次性）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "a1b2")
	public String yzm;

	@Schema(description = "公司 ID（可选；>0 时覆盖 claims/拦截器租户；均无效 → 422 请提供激活链接中的 company_id（与邮件 URL 中一致））",
			example = "1")
	public Object company_id;

	@Schema(description = "小程序 appid（可选；写 members.wxa_appid）")
	public String wxa_appid;

	@Schema(description = "授权方 appid（可选；写 members.authorizer_appid）")
	public String authorizer_appid;

	@Schema(description = "性别（可选；int 归一，缺省 0）", example = "0")
	public Object sex;

	@Schema(description = "用户名（可选；空 → 随机 8 位）")
	public String username;

	@Schema(description = "头像 URL（可选；缺省空串）")
	public String avatar;

	@Schema(description = "邀请人 ID（可选；long 归一，缺省 0）")
	public Object inviter_id;

	@Schema(description = "来源标记（可选；缺省 default）", example = "default")
	public String source_from;

	@Schema(description = "来源 ID（可选；long 归一，缺省 0）")
	public Object source_id;

	@Schema(description = "监控 ID（可选；long 归一，缺省 0）")
	public Object monitor_id;

	@Schema(description = "激活页基础地址（可选；**第三回退**：mailSetting EMAIL_ACTIVATION_H5_DOMAIN → common.h5_base_url → 本键；全空 → 422 请配置激活页基础地址（activation_base_url））",
			example = "https://h5.example.com")
	public String activation_base_url;
}
