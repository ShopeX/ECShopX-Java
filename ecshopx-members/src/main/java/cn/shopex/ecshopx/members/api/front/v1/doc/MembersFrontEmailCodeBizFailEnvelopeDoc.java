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
 * 仅 OpenAPI 文档；H5 会员邮箱验证码/激活邮件业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MemberEmailFrontController.sendCode / MemberEmailVerificationService.sendVerificationCode /
 * MemberEmailActivationService.sendActivationLinkEmail）：
 * 请提供激活链接中的 company_id（与邮件 URL 中一致）；邮箱验证码用途无效（purpose 非 activate/login）；
 * 无法发送激活邮件，请确认邮箱已注册且尚未激活（activate）；邮箱格式不正确（login）；图片验证码错误；
 * 发送过于频繁，请稍后再试（冷却期，**本端点不做重发端点的文案映射**）；
 * 该邮箱今日发送次数已达上限 / 请求过于频繁，请稍后再试（IP/设备日限）；
 * 请配置激活页基础地址（activation_base_url）（activate）；店铺邮件未配置，无法发送；邮件发送失败（SMTP）。
 */
@Schema(
		name = "MembersFrontEmailCodeBizFailEnvelope",
		description = "邮箱验证码/激活邮件业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontEmailCodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontEmailCodeBizFailDataDoc data;

	@Schema(name = "MembersFrontEmailCodeBizFailData")
	public static class MembersFrontEmailCodeBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 10 条）", example = "发送过于频繁，请稍后再试")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
