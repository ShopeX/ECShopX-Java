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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；企微导购鉴权 401 Dingo 信封（QywxSalespersonAuthInterceptor.writeDingoJson：BadRequest /Unauthorized 401001/Forbidden 403001；真实 HTTP 401）。
 */
@Schema(name = "GoodsQywxAuth401Envelope")
public class GoodsQywxAuth401EnvelopeDoc {

	@Schema(description = "鉴权失败 data（拦截器直写，真实 HTTP 401）")
	public GoodsQywxAuth401Data data;

	@Schema(name = "GoodsQywxAuth401Data")
	public static class GoodsQywxAuth401Data {

		@Schema(description = "错误文案（异常原文；缺省兜底）", example = "Unable to authenticate wxapp user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401", example = "401")
		public Integer status_code;
	}
}
