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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 拦截器 Dingo 信封，对应
 * {@code AdminAuthInterceptor.writeUnauthorized}：缺失/非法 Bearer、token 过期/校验失败 →
 * HTTP 401 {@code {"data":{"message":...,"status_code":401}}}（无 code 键）。
 */
@Schema(name = "ChinaumsAuthFailDingoEnvelope")
public class ChinaumsAuthFailDingoEnvelopeDoc {

	@Schema(description = "错误详情")
	public ChinaumsAuthFailDingoDataDoc data;

	@Schema(name = "ChinaumsAuthFailDingoData")
	public static class ChinaumsAuthFailDingoDataDoc {

		@Schema(
				description = "错误文案（缺失/非法头为固定英文文案；过期为「登录验证错误」）",
				example = "Failed to authenticate because of bad credentials or an invalid authorization header.")
		public String message;

		@Schema(description = "业务状态码，固定 401（HTTP 亦 401）", example = "401")
		public Integer status_code;
	}
}