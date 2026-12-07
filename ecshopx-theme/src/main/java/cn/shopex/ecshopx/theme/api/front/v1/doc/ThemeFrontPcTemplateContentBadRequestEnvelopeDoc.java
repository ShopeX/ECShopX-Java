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
 * 仅 OpenAPI 文档；PC 模板内容**参数错误**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_422}
 * → {@code {"data":{message,status_code:422}}}，无 code 键；文案硬编码中文）。
 *
 * <ul>
 *   <li>**缺少company_id** —— 显式传了但空白/非数字/≤0；或未传且无 claims；或 claims 公司缺失/非数字/&lt;1</li>
 *   <li>**缺少或错误的page_type** —— 不在 home/header/footer/custom/product_list 之内（缺省视为 home）</li>
 *   <li>**缺少page_id** —— page_type=custom 且 page_id 为空/"0"（PHP empty 语义）</li>
 * </ul>
 *
 * <p>distributor_id 非数字/负数**不报错**，宽松归 0。
 */
@Schema(
		name = "ThemeFrontPcTemplateContentBadRequestEnvelope",
		description = "PC 模板内容参数错误信封（HTTP 200，data.status_code=422）")
public class ThemeFrontPcTemplateContentBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontPcTemplateContentBadRequestDataDoc data;

	@Schema(name = "ThemeFrontPcTemplateContentBadRequestData")
	public static class ThemeFrontPcTemplateContentBadRequestDataDoc {

		@Schema(
				description = "错误文案",
				example = "缺少或错误的page_type",
				allowableValues = {"缺少company_id", "缺少或错误的page_type", "缺少page_id"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
