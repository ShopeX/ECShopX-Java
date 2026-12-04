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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；直连绑定成功行（buildDirectAuthorizedResponseMap：17 恒有键 + updated_at/created_at 条件键 + **is_direct 恒 1** + authorizer_appid，最多 21 键）。
 * 直连固定值：authorizer_refresh_token/user_name/alias/qrcode_url/head_img/principal_name/func_info 空串；business_info/miniprograminfo 恒「{}」文本；verify_type_info 恒 -1。
 */
@Schema(name = "WechatDirectBindRow")
public class WechatDirectBindRowDoc {

	@Schema(description = "授权刷新令牌（直连恒空串）", example = "")
	public String authorizer_refresh_token;

	@Schema(description = "帐号名称", example = "示例小程序")
	public String nick_name;

	@Schema(description = "原始 ID（直连恒空串）", example = "")
	public String user_name;

	@Schema(description = "微信号（直连恒空串）", example = "")
	public String alias;

	@Schema(description = "二维码 URL（直连恒空串）", example = "")
	public String qrcode_url;

	@Schema(description = "头像 URL（直连恒空串）", example = "")
	public String head_img;

	@Schema(description = "帐号类型（miniprogram=3 / offiaccount=2）", example = "3")
	public Integer service_type_info;

	@Schema(description = "认证类型（直连恒 -1）", example = "-1")
	public Integer verify_type_info;

	@Schema(description = "功能开通状况（直连恒「{}」文本）", example = "{}")
	public String business_info;

	@Schema(description = "主体名称（直连恒空串）", example = "")
	public String principal_name;

	@Schema(description = "账号介绍（入参 signature，缺省空串）", example = "示例小程序介绍")
	public String signature;

	@Schema(description = "授权权限集（直连恒空串）", example = "")
	public String func_info;

	@Schema(description = "小程序配置（直连恒「{}」文本）", example = "{}")
	public String miniprograminfo;

	@Schema(description = "appsecret（入参 trim）", example = "demo-appsecret")
	public String authorizer_appsecret;

	@Schema(description = "绑定状态（成功恒 bind）", example = "bind")
	public String bind_status;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "操作者ID", example = "10")
	public Long operator_id;

	@Schema(description = "更新时间（条件键；yyyy-MM-dd HH:mm:ss）", example = "2026-12-04 12:00:00")
	public String updated_at;

	@Schema(description = "创建时间（条件键：仅新插入；yyyy-MM-dd HH:mm:ss）", example = "2026-12-04 12:00:00")
	public String created_at;

	@Schema(description = "是否直连（**恒 1**）", example = "1")
	public Integer is_direct;

	@Schema(description = "appid（恒有，最后输出）", example = "wx1234567890abcdef")
	public String authorizer_appid;
}
