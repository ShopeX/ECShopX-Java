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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；theme front **缺少 company 上下文**信封（**真实 HTTP 401**，Dingo 形态）。
 *
 * <p>证据：Controller.parseCompanyId 在 H5_COMPANY_ID 属性缺失/空白/非数字/≤0 时抛
 * {@code UnauthorizedException("缺少 company 上下文")}；类级 {@code unauthorized=true} 且
 * {@code unauthorizedPassMessage} 默认 false → **固定英文文案覆盖** + code 401001。
 *
 * <p>**「缺少 company 上下文」不会出现在响应中**。本端点为 @FrontNoAuth（不校验会员 JWT）。
 */
@Schema(
		name = "ThemeFrontUnauthorized401Envelope",
		description = "缺少 company 上下文（真实 HTTP 401，Dingo 401001，固定英文文案）")
public class ThemeFrontUnauthorized401EnvelopeDoc {

	@Schema(description = "401 data（Dingo 形态）")
	public ThemeFrontUnauthorized401DataDoc data;

	@Schema(name = "ThemeFrontUnauthorized401Data")
	public static class ThemeFrontUnauthorized401DataDoc {

		@Schema(description = "错误文案（固定英文，覆盖 i18n/硬编码原文）", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（HTTP 亦为 401）", example = "401")
		public Integer status_code;
	}
}
