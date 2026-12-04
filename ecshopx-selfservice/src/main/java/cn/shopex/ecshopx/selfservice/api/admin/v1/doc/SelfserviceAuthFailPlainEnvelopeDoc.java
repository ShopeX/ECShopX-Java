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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 plain ApiResult 形态：类注解 unauthorized=false（RegistrationActivityController），
 * 方法内 Operator JWT 属性缺失/空 Map 抛 UnauthorizedException（固定英文句），GlobalExceptionHandler 非 Dingo 分支
 * → HTTP 401 {"code":401,"msg":原文案}（NON_NULL，data 省略；**无 401001 包装**）。
 */
@Schema(name = "SelfserviceAuthFailPlainEnvelope")
public class SelfserviceAuthFailPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（原样透出）：Failed to authenticate because of bad credentials or an invalid authorization header.",
			example = "Failed to authenticate because of bad credentials or an invalid authorization header.")
	public String msg;
}
