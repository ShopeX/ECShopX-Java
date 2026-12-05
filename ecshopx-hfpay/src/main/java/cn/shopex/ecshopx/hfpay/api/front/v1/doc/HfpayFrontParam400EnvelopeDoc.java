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

package cn.shopex.ecshopx.hfpay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；hfpay front BadRequest 嵌入 400 信封（类级 DINGO_400 → HTTP 200 {data:{message,status_code:400}}，无 code 键）。
 */
@Schema(name = "HfpayFrontParam400Envelope")
public class HfpayFrontParam400EnvelopeDoc {

	@Schema(description = "嵌入 400 data（BadRequest + 类级 DINGO_400 → HTTP 200，无 code 键）")
	public HfpayFrontParam400Data data;

	@Schema(name = "HfpayFrontParam400Data")
	public static class HfpayFrontParam400Data {

		@Schema(description = "错误文案", example = "缺少必填参数: card_num")
		public String message;

		@Schema(description = "嵌入状态码，固定 400", example = "400")
		public Integer status_code;
	}
}
