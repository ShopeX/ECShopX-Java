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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 等级绑定券列表参数失败包装信封（**HTTP 仍 200**，类级 DINGO_400 → 嵌入 400，无 code/errors 键）。
 * 证据：{@code UserDiscountController.parseBindCardListTypeParamOrThrow}——type 非 vip_grade/grade（非空但非法）
 * → BadRequestException("The selected type is invalid.") → GlobalExceptionHandler DINGO_400（无嵌入码 → 400）。
 * grade_id 缺失/非法与 type 空白走 ResourceException 嵌入 422（见 KaquanFrontBindCardListBizFailEnvelope）。
 */
@Schema(
		name = "KaquanFrontBindCardListParam400Envelope",
		description = "type 非法包装信封（HTTP 200，data.status_code=400）")
public class KaquanFrontBindCardListParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontBindCardListParam400DataDoc data;

	@Schema(name = "KaquanFrontBindCardListParam400Data")
	public static class KaquanFrontBindCardListParam400DataDoc {

		@Schema(description = "错误文案，固定：The selected type is invalid.", example = "The selected type is invalid.")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}