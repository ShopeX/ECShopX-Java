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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；App 短信验证码请求体（{@code @FlexibleBody Map}，required 缺省 true）。
 * 证据：{@code OperatorAppAnonymousController.getAppSmsCode}（query 首个非空白值 + body 覆盖；
 * stringVal：toString+trim，空串归 null）→ {@code OperatorAppSmsCodeService.sendAppSmsCode}
 * （mobile 必填且 ^1\d{10}$；type 缺省 login 且仅接受 login）。
 */
@Schema(
		name = "CompanysOperatorAppSmsCodeBody",
		description =
				"App 短信验证码请求体（仅读 mobile/type 两键，其余键忽略；值 toString+trim、空串归 null。"
						+ "请求体必需：缺失/空 →「请求体不能为空」HTTP 200+422）")
public class CompanysOperatorAppSmsCodeBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "手机号（必填：trim 后须匹配 ^1\\d{10}$，否则「手机号码错误」；"
					+ "须已关联 staff 云店账号且未在企业微信店务端绑定）",
			example = "13800138000")
	public String mobile;

	@Schema(
			description = "短信验证类型（可选：null/空白归 login；**仅接受 login**，其余 →「错误的短信验证类型」）",
			example = "login")
	public String type;
}