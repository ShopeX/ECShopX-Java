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
 * 仅 OpenAPI 文档；H5 重发激活邮件业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MemberEmailFrontController.resendActivation / MemberEmailActivationService.sendActivationLinkEmail /
 * MemberEmailVerificationService）：
 * 请提供激活链接中的 company_id（与邮件 URL 中一致）（租户全缺）；邮箱格式不正确；
 * 无法发送激活邮件，请确认邮箱已注册且尚未激活；图片验证码错误（token/yzm 缺失或不匹配）；
 * 请勿频繁请求，稍后再做尝试（冷却期内，控制器把 发送过于频繁，请稍后再试 映射为本文案）；
 * 该邮箱今日发送次数已达上限 / 请求过于频繁，请稍后再试（IP/设备日限）；
 * 请配置激活页基础地址（activation_base_url）；店铺邮件未配置，无法发送；邮件发送失败（SMTP）。
 * 鉴权面公开：拦截器租户解析失败 → 真实 401（body company_id 可兜底）。
 */
@Schema(
		name = "MembersFrontEmailActivationResendBizFailEnvelope",
		description = "重发激活邮件业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontEmailActivationResendBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontEmailActivationResendBizFailDataDoc data;

	@Schema(name = "MembersFrontEmailActivationResendBizFailData")
	public static class MembersFrontEmailActivationResendBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 9 条）", example = "请勿频繁请求，稍后再做尝试")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
