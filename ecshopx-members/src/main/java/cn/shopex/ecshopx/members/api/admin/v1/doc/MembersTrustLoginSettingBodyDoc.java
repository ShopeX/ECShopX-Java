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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存信任登录状态请求体（{@code @FlexibleBody(required=false) Map}，覆盖同名 query）。
 * 证据：{@code TrustLoginController.saveStatusSetting}（:65-120）——6 个 @RequestParam（type/name/app_id/secret/loginversion/status）
 * 非 null 入 merged，body 键覆盖；appId→app_id、loginVersion→loginversion 别名仅 snake 键缺省时生效；
 * {@code AdminTrustLoginListService.saveStatusSetting}（:120-184）读 loginversion（版本选择 standard/touch）、type（行选择）、
 * 行既有键（type/app_id/secret/name/status）与 extra_config。
 * extra_config：JSON 对象/字符串；mergeExtraConfigOnSave（:148-170）incoming 非法 → 保留既有；
 * private_key/team_id/key_id 值 "***" → 保留既有；apple 行校验（assertAppleExtraConfigValid:172-186）。
 * 全部键可选；loginversion/type 缺失或无效 → data=false（仍 200 成功信封）。
 */
@Schema(
		name = "MembersTrustLoginSettingBody",
		description = "保存信任登录状态请求体（9 键均可选；覆盖同名 query；loginversion+type 有效才保存）")
public class MembersTrustLoginSettingBodyDoc {

	@Schema(description = "登录渠道类型（行选择；weixin/apple/google/facebook/line；缺失/查无 → data=false）", example = "weixin")
	public String type;

	@Schema(description = "渠道显示名（更新行 name 键）", example = "微信")
	public String name;

	@Schema(description = "应用 app_id（更新行 app_id 键）", example = "wx1234567890")
	public String app_id;

	@Schema(description = "应用 secret（更新行 secret 键）", example = "")
	public String secret;

	@Schema(description = "版本段（**行选择器**：standard/touch；缺失/非法 → data=false）", example = "standard")
	public String loginversion;

	@Schema(description = "启用状态（归一：Boolean true/数字 1/\"true\"/\"1\" → true，其余 false）", example = "true")
	public Object status;

	@Schema(description = "扩展配置（JSON 对象/字符串；\"***\" 保留既有 private_key/team_id/key_id；apple 需完整 private_key+team_id+key_id 否则 422）",
			example = "{\"private_key\":\"***\",\"team_id\":\"TEAM123\",\"key_id\":\"KEY123\"}")
	public Object extra_config;

	@Schema(description = "app_id 别名（仅 app_id 缺省时生效）", example = "wx1234567890")
	public String appId;

	@Schema(description = "loginversion 别名（仅 loginversion 缺省时生效）", example = "standard")
	public String loginVersion;
}