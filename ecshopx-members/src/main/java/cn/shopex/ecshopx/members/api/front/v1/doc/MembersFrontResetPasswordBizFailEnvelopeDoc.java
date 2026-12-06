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
 * 仅 OpenAPI 文档；H5 手机重置密码业务失败信封（**HTTP 仍 200**，双路径）：
 * BadRequestException（参数/密码格式）→ GlobalExceptionHandler DINGO_400 → {"data":{message,status_code:400}}——
 * 手机号必填！/ 密码必填！/ 密码只能是字母和数字的组合！/ 密码长度6～16个字符之间！；
 * ResourceException → MembersFrontV1ExceptionAdvice → {"data":{message,status_code:422}}——
 * 该手机号还没有注册 / 手机号必填（checkSmsVcode phone 空）/ 验证码必填 / 短信验证码错误 / 更新的用户不存在！。
 * 鉴权面公开：拦截器租户解析失败 → 真实 401（MembersFrontUnauthorizedDingoEnvelope）。
 */
@Schema(
		name = "MembersFrontResetPasswordBizFailEnvelope",
		description = "手机重置密码业务失败信封（HTTP 200，data.status_code=400/422）")
public class MembersFrontResetPasswordBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontResetPasswordBizFailDataDoc data;

	@Schema(name = "MembersFrontResetPasswordBizFailData")
	public static class MembersFrontResetPasswordBizFailDataDoc {

		@Schema(description = "错误文案（400 参数/格式 4 条；422 注册/验证码/更新 5 条，见类注释）", example = "短信验证码错误")
		public String message;

		@Schema(description = "嵌入状态码（HTTP 仍为 200）：400 参数/密码格式 / 422 业务失败", example = "422")
		public Integer status_code;
	}
}
