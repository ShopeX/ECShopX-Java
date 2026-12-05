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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；front 鉴权失败 Dingo data（真实 HTTP 401）。code 二态：401001（JWT 缺失/无效/黑名单/verify 失败）/ 401002（claims.disabled → UnauthorizedException(该账号已被禁用.) → GlobalExceptionHandler.dingoStyleDisabled401，真实 401 非 403）。
 */
@Schema(name = "DepositFrontUnauthorizedDingoData")
public class DepositFrontUnauthorizedDingoDataDoc {

	@Schema(description = "错误文案（Unable to authenticate user. / 该账号已被禁用.）", example = "Unable to authenticate user.")
	public String message;

	@Schema(description = "业务码（401001 / 401002）", example = "401001")
	public Integer code;

	@Schema(description = "状态码，固定 401", example = "401")
	public Integer status_code;
}
