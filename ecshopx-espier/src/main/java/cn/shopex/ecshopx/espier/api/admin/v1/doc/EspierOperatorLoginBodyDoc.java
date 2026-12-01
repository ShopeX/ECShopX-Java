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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；登录请求体（{@code @FlexibleBody @Valid OperatorLoginRequest} DTO，8 字段）。
 * 证据：{@code OperatorLoginRequest}（username/password @NotBlank；logintype @JsonAlias login_type/logintype；
 * 未知 JSON 键忽略 @JsonIgnoreProperties）；{@code FlexibleBodyMethodArgumentResolver}：
 * application/json → readValue(DTO)；否则 form/query toObjectMap → convertValue(DTO)（回退 ServletRequestDataBinder，login_type setter 兼容）；
 * 体缺失且 required → BadRequestException「请求体不能为空」（DINGO_422 → 200+422）；
 * @Valid 失败 → MethodArgumentNotValidException → **真实 HTTP 422** 标准 ApiResult {code:422,msg:"字段: 消息; ..."}。
 * {@code OperatorLoginFacade.login}：logintype 空白 → localadmin；code 空白且 oauthadmin → 用 username 作 Prism code；
 * params 透传 username/password/logintype/code/product_model/agreement_id/token/yzm。
 * {@code OperatorAuthService.retrieveByCredentials}：img_code 等级须 token/yzm（「请输入token」/「请输入vcode」422；
 * 校验失败「图形验证码错误」422）；logintype 分支 localadmin/dealer/staff/distributor/supplier/oauthadmin/shuyunadmin/
 * oauthworkwechat/workwechatbind/oauthwechat/wechatbinddistributor 系列/merchant/admin（default→localadmin）。
 * localadmin：手机号或登录名查 admin 操作员，BCrypt 校验；账号不存在/密码错误 → ResourceException 嵌入 403；
 * 失败计数 >5/30 分钟 → ForbiddenException「失败次数过多，请30分钟后重试」（200+403）。
 */
@Schema(
		name = "EspierOperatorLoginBody",
		description = "登录请求体（username/password 必填；logintype 缺省 localadmin；img_code 等级须 token/yzm）")
public class EspierOperatorLoginBodyDoc {

	@Schema(
			description = "账号（必填 @NotBlank，缺失 → 真实 422 校验信封；localadmin 为登录名或 11 位手机号；"
					+ "oauthadmin 且 code 空白时本值用作 Prism OAuth code）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "admin")
	public String username;

	@Schema(
			description = "密码（必填 @NotBlank，缺失 → 真实 422 校验信封；BCrypt 校验，错误 → 嵌入 403「账号密码错误，请重新登录」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "******")
	public String password;

	@Schema(
			description = "登录类型（可选，空白缺省 localadmin；JSON 别名 login_type/logintype，form 字段 login_type；"
					+ "未知值走 default 分支按 localadmin 处理）",
			allowableValues = {
				"localadmin", "dealer", "staff", "distributor", "supplier", "oauthadmin", "shuyunadmin",
				"oauthworkwechat", "workwechatbind", "oauthwechat", "wechatbinddistributor",
				"wechatbinddistributorbyusername", "wechatbinddistributorbylite", "merchant", "admin"},
			example = "localadmin")
	public String logintype;

	@Schema(description = "产品模型（可选；透传，作为 JWT menu_type 缺省值）", example = "platform")
	public String product_model;

	@Schema(description = "协议 ID（可选；透传）", example = "105")
	public String agreement_id;

	@Schema(description = "图形验证码 token（ADMIN_LOGIN_CHECK_LEVEL=img_code 时必填，空白 → 嵌入 422「请输入token」）", example = "")
	public String token;

	@Schema(description = "图形验证码（img_code 等级时必填，空白 → 嵌入 422「请输入vcode」；错误 → 「图形验证码错误」）", example = "")
	public String yzm;

	@Schema(description = "Prism OAuth 授权码（oauthadmin 用；空白时回退用 username）", example = "")
	public String code;
}