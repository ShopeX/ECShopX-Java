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
 * 仅 OpenAPI 文档；401 plain 失败信封：控制器 {@code UnauthorizedException("未登录")}，
 * DingoResponse 未开 unauthorized（默认 false）→ {@code GlobalExceptionHandler} plain 形态
 * HTTP 401 {@code ApiResult.fail(401, "未登录")}（NON_NULL，data 省略，原文案透出）。
 */
@Schema(name = "ChinaumsAuthFailPlainEnvelope", description = "401 plain ApiResult 形态（控制器未登录）")
public class ChinaumsAuthFailPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案，固定「未登录」", example = "未登录")
	public String msg;
}