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
 * 仅 OpenAPI 文档；模板组件商品**参数错误**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 code 键；文案均硬编码中文）。
 *
 * <p>可证文案：data_value 无效 / distributor_id 无效 / regionauth_id 无效 / sort_gte 无效 /
 * num 无效 / page 无效 / pageSize 无效。
 *
 * <p>触发口径：data_value 任一分段非数字；distributor_id 传了非整数；regionauth_id 传了非整数（BigDecimal 精确取长整）；
 * **sort_gte 传了但空白或非整数**；num 非整数（≤0 归 10 不报错）；page 非整数或 &lt;1；pageSize 传了非整数或 ≤0。
 */
@Schema(
		name = "ThemeFrontWidgetItemsBadRequestEnvelope",
		description = "模板组件商品参数错误信封（HTTP 200，data.status_code=400）")
public class ThemeFrontWidgetItemsBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontWidgetItemsBadRequestDataDoc data;

	@Schema(name = "ThemeFrontWidgetItemsBadRequestData")
	public static class ThemeFrontWidgetItemsBadRequestDataDoc {

		@Schema(
				description = "错误文案",
				example = "data_value 无效",
				allowableValues = {
					"data_value 无效", "distributor_id 无效", "regionauth_id 无效", "sort_gte 无效",
					"num 无效", "page 无效", "pageSize 无效"
				})
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
