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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 失败信封（双形态）：
 * <ul>
 *   <li>{@code AdminAuthInterceptor.writeUnauthorized}：缺失/非法 Bearer、token 过期/校验失败 →
 *       HTTP 401 {@code {"data":{"message":...,"status_code":401}}}（无 code 键）；</li>
 *   <li>控制器 {@code UnauthorizedException("未登录")}：类注解未开 unauthorized（默认 false），
 *       {@code GlobalExceptionHandler} 走 plain 形态 → HTTP 401
 *       {@code {"code":401,"msg":"未登录"}}（NON_NULL，data 省略）。</li>
 * </ul>
 */
@Schema(name = "AliyunsmsAuthFailPlainEnvelope", description = "401 plain ApiResult 形态（控制器未登录）")
public class AliyunsmsAuthFailPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案，固定「未登录」", example = "未登录")
	public String msg;
}