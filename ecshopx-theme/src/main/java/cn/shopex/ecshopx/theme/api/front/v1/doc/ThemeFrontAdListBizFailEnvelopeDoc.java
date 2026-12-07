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
 * 仅 OpenAPI 文档；广告列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案是**未翻译的 i18n key 字面量**（代码直接 new ResourceException("validation.required") 等）：
 * <ul>
 *   <li>**validation.required** —— ad_type 缺省/空白，或 page_type 缺省/空白</li>
 *   <li>**validation.in** —— ad_type 不属 popup/carousel</li>
 * </ul>
 */
@Schema(
		name = "ThemeFrontAdListBizFailEnvelope",
		description = "广告列表业务失败信封（HTTP 200，data.status_code=422，文案为 i18n key 字面量）")
public class ThemeFrontAdListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontAdListBizFailDataDoc data;

	@Schema(name = "ThemeFrontAdListBizFailData")
	public static class ThemeFrontAdListBizFailDataDoc {

		@Schema(
				description = "错误文案（**未翻译的 key 字面量**）",
				example = "validation.in",
				allowableValues = {"validation.required", "validation.in"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
