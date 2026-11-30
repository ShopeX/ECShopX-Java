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
 * 仅 OpenAPI 文档；绑定微信手机号请求体（8 键均必填），对应 DTO
 * {@code BindWechatDistributorByMobileRequest}（全 @NotBlank）。Bean Validation 按
 * companyId/mobile/vcode/checkToken/appId/appType/openid/unionid 顺序取首条违规，
 * 失败 HTTP 200 + data.status_code=422 + data.message + data.errors。mobile 另须匹配 ^1[23456789]\d{9}$。
 * logintype 强制 wechatbinddistributor。
 */
@Schema(
		name = "CompanysOperatorWechatBindMobileBody",
		description = "绑定微信手机号请求体（8 键均必填；@FlexibleBody 缺省 required=true，空体报「请求体不能为空」）")
public class CompanysOperatorWechatBindMobileBodyDoc {

	@Schema(description = "租户 ID（必填；空白「company_id必填」；服务侧须可解析为 long）", example = "100",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String company_id;

	@Schema(description = "微信应用 appid（必填；空白「app_id不能为空」）", example = "wx123",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String app_id;

	@Schema(description = "微信应用类型（必填；空白「app_type不能为空」）", example = "wx",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String app_type;

	@Schema(description = "微信 openid（必填；空白「openid不能为空」）", example = "oABC123",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String openid;

	@Schema(description = "微信 unionid（必填；空白「unionid不能为空」）", example = "uABC123",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String unionid;

	@Schema(description = "手机号（必填；空白「请输入手机号码」；trim 后须 ^1[23456789]\\d{9}$，否则「请输入合法手机号码」）",
			example = "13800000000", requiredMode = Schema.RequiredMode.REQUIRED)
	public String mobile;

	@Schema(description = "短信验证码（必填；空白「请输入短信验证码」；login 通道校验，不符「短信验证码错误」）", example = "123456",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String vcode;

	@Schema(description = "重绑定校验 token（必填；空白「check_token不能为空」；不符「校验信息失效，请重新绑定」）", example = "md5token",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String check_token;
}