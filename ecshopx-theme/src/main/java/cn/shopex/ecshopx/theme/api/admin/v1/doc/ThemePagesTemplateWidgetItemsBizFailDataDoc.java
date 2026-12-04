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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板组件商品参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemePagesTemplateWidgetItemsBizFailData")
public class ThemePagesTemplateWidgetItemsBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ num 无效（非整数）/ page 无效（非整数/<1）/ pageSize 无效（键存在且非整数/≤0）/ distributor_id 无效（非整数）/ regionauth_id 无效（非整值数字）/ sort_gte 无效（键存在且空白/非整数）/ data_value 无效（distributor 分支）",
			example = "num 无效")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
