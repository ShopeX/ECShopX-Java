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
 * 仅 OpenAPI 文档；FrontAuth 拦截器 disabled（真实 HTTP 403 Dingo，writeDingoUnauthorized 403001）。
 */
@Schema(name = "DepositFrontDisabled403Data")
public class DepositFrontDisabled403DataDoc {

	@Schema(description = "固定文案", example = "该账号已被禁用.")
	public String message;

	@Schema(description = "业务码，固定 403001", example = "403001")
	public Integer code;

	@Schema(description = "状态码，固定 403", example = "403")
	public Integer status_code;
}
