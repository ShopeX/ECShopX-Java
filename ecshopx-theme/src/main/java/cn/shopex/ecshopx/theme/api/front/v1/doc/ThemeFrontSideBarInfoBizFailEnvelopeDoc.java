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
 * 仅 OpenAPI 文档；侧边栏设置**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**validation.required**（**未翻译的 i18n key 字面量**）—— page_type 缺省/空白。
 * 该校验发生在 company 解析之前。
 */
@Schema(
		name = "ThemeFrontSideBarInfoBizFailEnvelope",
		description = "侧边栏设置业务失败信封（HTTP 200，data.status_code=422，文案为 key 字面量）")
public class ThemeFrontSideBarInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontSideBarInfoBizFailDataDoc data;

	@Schema(name = "ThemeFrontSideBarInfoBizFailData")
	public static class ThemeFrontSideBarInfoBizFailDataDoc {

		@Schema(description = "错误文案，固定「validation.required」", example = "validation.required")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
