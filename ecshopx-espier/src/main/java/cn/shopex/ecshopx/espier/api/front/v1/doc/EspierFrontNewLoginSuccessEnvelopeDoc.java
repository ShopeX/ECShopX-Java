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
 * 仅 OpenAPI 文档；C端新登录成功信封（**非标准 ApiResult**：Map.of(data,…) 直出，恒仅 data 一键，无 code/msg）。
 * data 恒 4 键 token/pre_login_data/status/error_message（FrontWxappNewLoginService.login）。
 * silent=0（缺省）失败 → ResourceException 缺少参数，登录失败！/ preLogin 各文案 → HTTP 200 嵌入 422；silent≠0 → status=0 + error_message（ResourceException 原文 / 其余 error!）。
 * 副作用：wxapp 分支 code2Session/解密手机号（微信第三方）、新会员注册、导购绑定、粉丝同步、老会员补同步；成功签发 H5 JWT。
 */
@Schema(name = "EspierFrontNewLoginSuccessEnvelope", description = "C端新登录裸信封（仅 data 键，无 code/msg）")
public class EspierFrontNewLoginSuccessEnvelopeDoc {

	@Schema(description = "登录结果 data（恒 4 键）")
	public EspierFrontNewLoginData data;

	@Schema(name = "EspierFrontNewLoginData", description = "登录结果（token/pre_login_data/status/error_message）")
	public static class EspierFrontNewLoginData {

		@Schema(description = "H5 JWT（成功非空；失败/静默失败 null）", nullable = true,
				example = "eyJhbGciOiJIUzI1NiJ9.example.token")
		public String token;

		@Schema(description = "预登录信息（local → {mobile:username}；wxapp → {user_id,open_id,unionid}；其余分支 null）",
				nullable = true, example = "{\"user_id\":101,\"open_id\":\"oABC\",\"unionid\":\"oABC\"}")
		public Object pre_login_data;

		@Schema(description = "状态（1 成功；0 失败——silent≠0 时凭证拒绝/异常均归 0）", example = "1")
		public Integer status;

		@Schema(description = "错误文案（成功 null；silent 失败：ResourceException 原文或 error!）", nullable = true)
		public String error_message;
	}
}
