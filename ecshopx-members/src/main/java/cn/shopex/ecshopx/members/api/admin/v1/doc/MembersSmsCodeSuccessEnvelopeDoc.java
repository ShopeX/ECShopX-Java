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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；短信验证码发送成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status",Boolean.TRUE))}，
 * MembersController.getSmsCode:421）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code AdminMemberSmsCodeSendService.getSmsCode}（:45-72）校验通过后
 * {@code MemberSmsVerificationCodeDeliveryService.deliver(companyId,mobile,type)} 发送短信，控制器固定返回 status=true。
 * 失败（均嵌入 422）：手机号码错误 / 该手机号已注册（type=sign 且手机号已存在）/ 请输入图片验证码token / 请输入图片验证码 / 图片验证码错误。
 * 副作用：消费图片验证码（Redis）+ 发送短信（第三方）。**本路由无 @Activated**。
 */
@Schema(name = "MembersSmsCodeSuccessEnvelope")
public class MembersSmsCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发送结果（恒 1 键）")
	public MembersSmsCodeDataDoc data;

	@Schema(name = "MembersSmsCodeData")
	public static class MembersSmsCodeDataDoc {

		@Schema(description = "发送状态（固定布尔 true）", example = "true")
		public Boolean status;
	}
}