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

package cn.shopex.ecshopx.supplier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；supplier front **鉴权失败**信封（**真实 HTTP 401**，Dingo 形态）。
 *
 * <p>两个来源同一形态：FrontAuth 拦截器直写（JWT 缺失/非法）；
 * 或 Controller 的 company_id/user_id 解析失败（claims 为空、缺失、非数字、≤0）抛
 * {@code UnauthorizedException("Unable to authenticate user.")}，类级 {@code unauthorized=true}
 * 且 {@code unauthorizedPassMessage} 默认 false → 固定英文文案 + code 401001。
 */
@Schema(
		name = "SupplierFrontUnauthorized401Envelope",
		description = "未登录/claims 无效（真实 HTTP 401，Dingo 401001）")
public class SupplierFrontUnauthorized401EnvelopeDoc {

	@Schema(description = "401 data（Dingo 形态）")
	public SupplierFrontUnauthorized401DataDoc data;

	@Schema(name = "SupplierFrontUnauthorized401Data")
	public static class SupplierFrontUnauthorized401DataDoc {

		@Schema(description = "错误文案，固定英文", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（HTTP 亦为 401）", example = "401")
		public Integer status_code;
	}
}
