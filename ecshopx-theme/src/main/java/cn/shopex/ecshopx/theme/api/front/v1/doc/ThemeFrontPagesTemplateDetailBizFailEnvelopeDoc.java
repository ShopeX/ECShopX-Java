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
 * 仅 OpenAPI 文档；模板详情**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}；文案均为硬编码中文）。
 *
 * <ul>
 *   <li>**模版ID错误** —— 显式传 pages_template_id&gt;0 但按 (company_id, 该 ID, 未删除) 查无模板</li>
 *   <li>**装修配置格式无效** —— weapp_setting.params（或语言分表值）解码后不是对象</li>
 * </ul>
 */
@Schema(
		name = "ThemeFrontPagesTemplateDetailBizFailEnvelope",
		description = "模板详情业务失败信封（HTTP 200，data.status_code=422）")
public class ThemeFrontPagesTemplateDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontPagesTemplateDetailBizFailDataDoc data;

	@Schema(name = "ThemeFrontPagesTemplateDetailBizFailData")
	public static class ThemeFrontPagesTemplateDetailBizFailDataDoc {

		@Schema(
				description = "错误文案（模版ID错误 / 装修配置格式无效）",
				example = "模版ID错误",
				allowableValues = {"模版ID错误", "装修配置格式无效"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
