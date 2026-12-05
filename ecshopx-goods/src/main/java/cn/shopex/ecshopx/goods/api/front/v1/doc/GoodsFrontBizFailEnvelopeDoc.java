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
 * 仅 OpenAPI 文档；goods front ResourceException 嵌入 422 信封（类级 DingoResponse resource=DINGO → HTTP 200 {data:{message,status_code:422}}，无 code 键）。
 */
@Schema(name = "GoodsFrontBizFailEnvelope")
public class GoodsFrontBizFailEnvelopeDoc {

	@Schema(description = "嵌入 422 data（ResourceException + 类级 DINGO → HTTP 200，无 code 键）")
	public GoodsFrontBizFailData data;

	@Schema(name = "GoodsFrontBizFailData")
	public static class GoodsFrontBizFailData {

		@Schema(description = "错误文案", example = "未获取到分类详情")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
