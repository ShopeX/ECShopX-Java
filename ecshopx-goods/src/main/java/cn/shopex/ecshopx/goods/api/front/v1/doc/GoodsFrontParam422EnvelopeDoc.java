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
 * 仅 OpenAPI 文档；goods front BadRequest embedded 422 信封（类级 DINGO_400 → resolveCode(embedded 422) → HTTP 200 {data:{message,status_code:422}}）。
 * fieldErrors（validation.required / validation.min.numeric / validation.integer）仅内部携带，通用 handler 不输出 errors 键（无 distribution 式 Advice）。
 */
@Schema(name = "GoodsFrontParam422Envelope")
public class GoodsFrontParam422EnvelopeDoc {

	@Schema(description = "嵌入 422 data（BadRequestException embedded 422 + 类级 DINGO_400 → HTTP 200，无 code 键；fieldErrors 不展开）")
	public GoodsFrontParam422Data data;

	@Schema(name = "GoodsFrontParam422Data")
	public static class GoodsFrontParam422Data {

		@Schema(description = "错误文案", example = "商品ID无效")
		public String message;

		@Schema(description = "嵌入状态码（embedded 422）", example = "422")
		public Integer status_code;
	}
}
