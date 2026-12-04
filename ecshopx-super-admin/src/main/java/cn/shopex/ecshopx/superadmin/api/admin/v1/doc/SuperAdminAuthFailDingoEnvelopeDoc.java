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


package cn.shopex.ecshopx.superadmin.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；AdminAuth 拦截器 401 Dingo 形态：缺失/非法 Bearer、token 过期/校验失败 →
 * HTTP 401 {"data":{message,status_code:401}}（无 code 键；message 为固定英文句或「登录验证错误」）。
 */
@Schema(name = "SuperAdminAuthFailDingoEnvelope")
public class SuperAdminAuthFailDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public SuperAdminAuthFailDingoDataDoc data;

	@Schema(name = "SuperAdminAuthFailDingoData")
	public static class SuperAdminAuthFailDingoDataDoc {

		@Schema(description = "错误文案：Failed to authenticate because of bad credentials or an invalid authorization header. / 登录验证错误",
				example = "Failed to authenticate because of bad credentials or an invalid authorization header.")
		public String message;

		@Schema(description = "业务状态码，固定 401（HTTP 亦 401）", example = "401")
		public Integer status_code;
	}
}
