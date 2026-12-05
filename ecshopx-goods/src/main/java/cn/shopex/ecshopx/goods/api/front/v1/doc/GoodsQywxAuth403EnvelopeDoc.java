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
 * 仅 OpenAPI 文档；企微导购鉴权 403 Dingo 信封（QywxSalespersonAuthInterceptor.writeDingoJson：BadRequest /Unauthorized 401001/Forbidden 403001；真实 HTTP 403）。
 */
@Schema(name = "GoodsQywxAuth403Envelope")
public class GoodsQywxAuth403EnvelopeDoc {

	@Schema(description = "鉴权失败 data（拦截器直写，真实 HTTP 403）")
	public GoodsQywxAuth403Data data;

	@Schema(name = "GoodsQywxAuth403Data")
	public static class GoodsQywxAuth403Data {

		@Schema(description = "错误文案（异常原文；缺省兜底）", example = "无权限")
		public String message;

		@Schema(description = "业务码，固定 403001", example = "403001")
		public Integer code;

		@Schema(description = "状态码，固定 403", example = "403")
		public Integer status_code;
	}
}
