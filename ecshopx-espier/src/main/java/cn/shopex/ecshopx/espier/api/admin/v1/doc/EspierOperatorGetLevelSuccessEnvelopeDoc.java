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
 * 仅 OpenAPI 文档；获取登录验证等级成功信封（**标准 ApiResult**，{@code ApiResult.ok({level})}，
 * AuthController.getLevel）。data 恒 1 键 level（string），证据：
 * {@code OperatorLoginFacade.getLoginCheckLevel} → {@code OperatorAuthService.getLoginCheckLevel}：
 * 返回配置 ADMIN_LOGIN_CHECK_LEVEL（@Value 缺省空串；null → ""）。
 * 唯一代码/前端语义值 "img_code"：登录须图形验证码（OperatorAuthService.checkImgCode；
 * ecshopx-admin 各登录页 level === 'img_code' 时拉取验证码）；空串/其它值不要求验证码。
 * 本端点匿名公开（登录前调用；无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 显式豁免本路径）。
 */
@Schema(name = "EspierOperatorGetLevelSuccessEnvelope")
public class EspierOperatorGetLevelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录验证等级（恒 1 键 level）")
	public EspierOperatorGetLevelDataDoc data;

	@Schema(name = "EspierOperatorGetLevelData")
	public static class EspierOperatorGetLevelDataDoc {

		@Schema(
				description = "登录验证等级（配置 ADMIN_LOGIN_CHECK_LEVEL，缺省空串；\"img_code\" → 登录须图形验证码；空串/其它值 → 不要求）",
				example = "img_code")
		public String level;
	}
}