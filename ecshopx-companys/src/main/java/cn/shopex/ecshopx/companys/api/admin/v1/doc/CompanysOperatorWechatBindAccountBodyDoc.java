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
 * 仅 OpenAPI 文档；绑定账号（微信按用户名绑定分销商）请求体（7 键均必填），对应 DTO
 * {@code BindWechatDistributorByUsernameRequest}（全 @NotBlank）。Bean Validation 按
 * companyId/appId/appType/openid/unionid/username/password 顺序取首条违规消息，
 * 失败 HTTP 200 + data.status_code=422 + data.message + data.errors（字段→消息列表）。
 * logintype 强制 wechatbinddistributorbyusername。
 */
@Schema(
		name = "CompanysOperatorWechatBindAccountBody",
		description = "绑定账号请求体（7 键均必填；@FlexibleBody 缺省 required=true，空体报「请求体不能为空」）")
public class CompanysOperatorWechatBindAccountBodyDoc {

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

	@Schema(description = "分销商账号姓名（必填；空白「请输入账号」；匹配 operators.username + distributor）", example = "店员甲",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String username;

	@Schema(description = "账号密码（必填；空白「请输入密码」）", example = "Abc12345",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String password;
}