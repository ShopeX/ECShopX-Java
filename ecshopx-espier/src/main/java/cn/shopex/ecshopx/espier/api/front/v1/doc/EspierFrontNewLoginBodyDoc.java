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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；C端新登录请求体（@FlexibleBody Map；query/form 首值合并后 JSON body 优先；Origin 头存在时覆写 origin）。
 * 按 auth_type 分支：local（username/password/vcode/check_type/auto_register）；wxapp（appid/code/iv/encryptedData 必填 + 23 键白名单透传：signature/rawData/uid/open_id/source_id/monitor_id/inviter_id/source_from/distributor_id/salesperson_id/invite_code/employee_auth/purchanse_share_code/puid/gu_user_id/dtid/work_userid/channel/shuyunappid）；
 * aliapp（code + 21 键白名单）；wx_offiaccount/social_oauth（merged 全量透传 resolver，social_oauth 补 version_tag 缺省 touch）。白名单外附加键仅 wx_offiaccount/social_oauth 分支透传。
 * company_id 取拦截器属性（不可由请求覆盖）；缺失/≤0 → 真实 401。
 */
@Schema(name = "EspierFrontNewLoginBody", description = "C端新登录请求（分支键集）")
public class EspierFrontNewLoginBodyDoc {

	@Schema(description = "登录方式（必填：local/wx_offiaccount/wxapp/aliapp/social_oauth；其余 → 422 缺少参数，登录失败！）", example = "wxapp")
	public String auth_type;

	@Schema(description = "静默模式（纯数字解析；非 0 → 失败不抛错改 status=0+error_message；缺省 0 抛 422）", example = "0")
	public Object silent;

	@Schema(description = "手机号/账号（local 分支；trim）", example = "13800000000")
	public String username;

	@Schema(description = "密码（local；trim）", example = "secret123")
	public String password;

	@Schema(description = "短信验证码（local；trim）", example = "123456")
	public String vcode;

	@Schema(description = "local 校验方式（缺省 password；vcode 走验证码）", example = "password")
	public String check_type;

	@Schema(description = "local 自动注册开关（纯数字解析同 silent）", example = "0")
	public Object auto_register;

	@Schema(description = "小程序 appid（wxapp/aliapp 必填；wxapp preLogin 缺失 → 422）", example = "wx1234567890abcdef")
	public String appid;

	@Schema(description = "授权 code（wxapp/aliapp 必填）", example = "081abc")
	public String code;

	@Schema(description = "加密向量（wxapp 必填）", example = "abcIV")
	public String iv;

	@Schema(description = "加密手机号数据（wxapp 必填；aliapp 白名单透传）", example = "encData")
	public String encryptedData;
}
