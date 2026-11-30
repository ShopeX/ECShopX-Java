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
 * 仅 OpenAPI 文档；企业微信 oauth 登录请求体，对应 DTO {@code WorkWechatOauthLoginRequest}
 * （code/company_id @NotBlank「缺少参数，登录失败」；token/yzm 可选，无类级 img_code 约束，
 * 但 ADMIN_LOGIN_CHECK_LEVEL=img_code 时服务侧 checkImgCode 要求二者）。
 * Bean Validation 按 code/companyId/token/yzm 顺序取首条违规，失败 HTTP 200 + data.status_code=400 + data.errors。
 */
@Schema(
		name = "CompanysOperatorWorkwechatOauthLoginBody",
		description = "企业微信oauth登录请求体（code/company_id 必填；@FlexibleBody 缺省 required=true，空体报「请求体不能为空」）")
public class CompanysOperatorWorkwechatOauthLoginBodyDoc {

	@Schema(description = "企业微信网页授权 code（必填；空白「缺少参数，登录失败」status_code=400；"
			+ "纯空白到服务侧报「该账号不在企业通讯录中」422）",
			example = "abcdef1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
	public String code;

	@Schema(description = "租户 ID（必填；空白「缺少参数，登录失败」status_code=400；"
			+ "服务侧 trim 后须可解析为 long 且 >0，否则「缺少参数，登录失败」status_code=422）",
			example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
	public String company_id;

	@Schema(description = "图形验证码 token（可选；ADMIN_LOGIN_CHECK_LEVEL=img_code 时服务侧必填，缺失报「请输入token」422）",
			example = "imgcode-token-abc")
	public String token;

	@Schema(description = "图形验证码值（可选；ADMIN_LOGIN_CHECK_LEVEL=img_code 时服务侧必填，缺失报「请输入vcode」422；"
			+ "校验失败报「图形验证码错误」422）", example = "a1b2")
	public String yzm;
}