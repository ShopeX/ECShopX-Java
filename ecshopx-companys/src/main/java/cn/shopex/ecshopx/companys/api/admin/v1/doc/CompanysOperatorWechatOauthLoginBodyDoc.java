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
 * 仅 OpenAPI 文档；微信 oauth 登录请求体，对应 DTO {@code WxOauthLoginRequest}
 * （code/company_id 必填；token/yzm 仅 ADMIN_LOGIN_CHECK_LEVEL=img_code 时必填，
 * 类级约束 @RequiresImgCodeWhenLevel「请输入图形验证码参数」）。
 * logintype 强制 oauthwechat（公众号网页授权 code 换 openid/unionid 后按已绑定关系登录）。
 */
@Schema(
		name = "CompanysOperatorWechatOauthLoginBody",
		description = "微信oauth登录请求体（@FlexibleBody 缺省 required=true，空体报「请求体不能为空」；"
				+ "code/company_id 缺失或空串报「缺少参数，登录失败」status_code=400）")
public class CompanysOperatorWechatOauthLoginBodyDoc {

	@Schema(description = "公众号网页授权 code（必填；null/空串「缺少参数，登录失败」；纯空白到微信侧报「该账号不在店务应用可见范围内」）",
			example = "071Abc000xyz123", requiredMode = Schema.RequiredMode.REQUIRED)
	public String code;

	@Schema(description = "租户 ID（必填；null/空串「缺少参数，登录失败」；须可解析为 long 且非 0，否则「缺少参数」status_code=400）",
			example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
	public String company_id;

	@Schema(description = "图形验证码 token（可选；ADMIN_LOGIN_CHECK_LEVEL=img_code 时必填，"
			+ "缺失报「请输入图形验证码参数」status_code=400 + data.errors）", example = "imgcode-token-abc")
	public String token;

	@Schema(description = "图形验证码值（可选；ADMIN_LOGIN_CHECK_LEVEL=img_code 时必填；"
			+ "校验失败报「图形验证码错误」status_code=422）", example = "a1b2")
	public String yzm;
}