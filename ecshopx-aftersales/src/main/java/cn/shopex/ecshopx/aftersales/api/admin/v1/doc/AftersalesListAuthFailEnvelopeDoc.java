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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 失败信封（双形态）：
 * <ul>
 *   <li>{@code AdminAuthInterceptor.writeUnauthorized}：缺失/非法 Bearer、token 过期/校验失败 →
 *       HTTP 401 {@code {"data":{"message":...,"status_code":401}}}（无 code 键）；</li>
 *   <li>{@code GlobalExceptionHandler.handleUnauthorizedByAnnotation}（类注解 unauthorized=true）：
 *       服务层 {@code UnauthorizedException("未登录")} → HTTP 401
 *       {@code {"data":{"message":"Unable to authenticate user.","code":401001,"status_code":401}}}
 *       （unauthorizedPassMessage=false，不透传「未登录」文案）。</li>
 * </ul>
 */
@Schema(name = "AftersalesListAuthFailEnvelope")
public class AftersalesListAuthFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public AftersalesListAuthFailDataDoc data;

	@Schema(name = "AftersalesListAuthFailData")
	public static class AftersalesListAuthFailDataDoc {

		@Schema(
				description =
						"错误文案：缺失/非法 Authorization 为固定英文句；token 过期/校验失败为「登录验证错误」；"
								+ "服务层未登录为「Unable to authenticate user.」",
				example =
						"Failed to authenticate because of bad credentials or an invalid authorization header.")
		public String message;

		@Schema(description = "业务码（仅服务层未登录形态携带，固定 401001；拦截器形态无此键）", example = "401001")
		public Integer code;

		@Schema(description = "HTTP 状态码（与响应状态一致，固定 401）", example = "401")
		public Integer status_code;
	}
}