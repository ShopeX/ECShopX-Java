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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；front 401 Dingo 信封（FrontNoAuth/FrontAuth 拦截器直写；类级 unauthorized=true）。
 * 匿名公司解析失败 → 401001 Unable to authenticate user.；JWT disabled → 401002 该账号已被禁用.（FrontNoAuth 亦可携带 JWT）。
 */
@Schema(name = "EspierFrontUnauthorizedDingoEnvelope")
public class EspierFrontUnauthorizedDingoEnvelopeDoc {

	@Schema(description = "401 data（Dingo 形态）")
	public EspierFrontUnauthorizedDingoData data;

	@Schema(name = "EspierFrontUnauthorizedDingoData")
	public static class EspierFrontUnauthorizedDingoData {

		@Schema(description = "错误文案", example = "Unable to authenticate user.")
		public String message;

		@Schema(description = "业务码（401001 鉴权失败 / 401002 账号禁用）", example = "401001")
		public Integer code;

		@Schema(description = "嵌入状态码，固定 401", example = "401")
		public Integer status_code;
	}
}
