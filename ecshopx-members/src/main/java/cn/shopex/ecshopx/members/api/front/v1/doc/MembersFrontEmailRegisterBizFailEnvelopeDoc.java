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
 * 仅 OpenAPI 文档；H5 邮箱注册业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MemberEmailFrontController.registerByEmail / MemberEmailRegisterService /
 * MemberPasswordPolicyService / MemberEmailRegistrationValidator / MemberSyntheticMobileService /
 * AdminMemberCreateMemberService.createMemberWithEmail）：
 * 请提供激活链接中的 company_id（与邮件 URL 中一致）；请填写邮箱与密码；请填写确认密码；两次输入的密码不一致；
 * 请输入图片验证码token / 请输入图片验证码 / 图片验证码错误；
 * 密码至少 8 位 / 密码需同时包含字母与数字 / 密码过于简单，请更换；
 * 邮件激活配置缺失（SMTP 配置或 H5 激活域名缺失/发件人格式非法）；系统繁忙，请稍后重试（占位手机号 80 次冲突）；
 * 该邮箱已注册；whitelist_tips（白名单开启且占位手机号不在白名单，缺省 登录失败，手机号不在白名单内！）；
 * 缺少默认等级 / 会员添加失败；请配置激活页基础地址（activation_base_url）；
 * 激活邮件排队失败，请稍后在发送邮箱邮件接口选择 purpose=activate 重发激活链接。
 */
@Schema(
		name = "MembersFrontEmailRegisterBizFailEnvelope",
		description = "邮箱注册业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontEmailRegisterBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontEmailRegisterBizFailDataDoc data;

	@Schema(name = "MembersFrontEmailRegisterBizFailData")
	public static class MembersFrontEmailRegisterBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举；whitelist_tips 为租户配置动态文案）", example = "该邮箱已注册")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
