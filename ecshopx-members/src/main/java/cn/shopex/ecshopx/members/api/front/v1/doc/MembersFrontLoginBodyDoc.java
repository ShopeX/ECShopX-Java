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
 * 仅 OpenAPI 文档；C端登录请求体（front MembersController.login，@FlexibleBody Map）。
 * 合并：H5LoginRequestAssembler——query/form 首值铺底 → JSON body 覆盖 → **Origin 头存在时覆写 origin**。
 * company_id：credentials 缺失时由 Origin 域名解析补齐（companyDomainLookupService）；local 分支 ≤0 → 422 缺少企业信息。
 * 分支键集派生自同源 espier EspierFrontNewLoginBodyDoc（同一批 H5AuthStrategy；本端点 auth_type 缺省 local、失败软返回 token=false 而非 422）。
 * local：username（手机号或邮箱）/password/vcode/check_type（password/mobile/email_otp）/auto_register/silent；
 * wxapp：appid/code/iv/encryptedData + 白名单透传；aliapp：code + 白名单；wx_offiaccount/social_oauth：全量透传。
 */
@Schema(name = "MembersFrontLoginBody", description = "C端新登录请求（分支键集）")
public class MembersFrontLoginBodyDoc {

	@Schema(description = "登录方式（**缺省 local**；可选 local/wxapp/oauth/wx_offiaccount/pc_wxqrcode/aliapp/social_oauth；未知值 → UNKNOWN 策略恒软失败 token=false）", example = "wxapp")
	public String auth_type;

	@Schema(description = "静默模式（local：布尔真值 → 未注册不抛错，签发 is_new=1 且 user_id null 的 token；其余策略各自语义）", example = "0")
	public Object silent;

	@Schema(description = "手机号/账号（local 分支；trim）", example = "13800000000")
	public String username;

	@Schema(description = "密码（local；trim）", example = "secret123")
	public String password;

	@Schema(description = "短信验证码（local；trim）", example = "123456")
	public String vcode;

	@Schema(description = "local 校验方式（缺省 password；mobile 短信验证码 / email_otp 邮箱验证码；其他 → 422 验证类型有误！）", example = "password")
	public String check_type;

	@Schema(description = "local 自动注册开关（纯数字解析同 silent）", example = "0")
	public Object auto_register;

	@Schema(description = "小程序 appid（wxapp/aliapp 分支必填；缺失 → 422 缺少小程序ID）", example = "wx1234567890abcdef")
	public String appid;

	@Schema(description = "授权 code（wxapp/aliapp 必填）", example = "081abc")
	public String code;

	@Schema(description = "加密向量（wxapp 必填）", example = "abcIV")
	public String iv;

	@Schema(description = "加密手机号数据（wxapp 必填；aliapp 白名单透传）", example = "encData")
	public String encryptedData;
}
