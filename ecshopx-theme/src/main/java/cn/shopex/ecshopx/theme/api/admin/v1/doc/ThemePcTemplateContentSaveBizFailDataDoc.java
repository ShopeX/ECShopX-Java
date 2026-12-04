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
 * 仅 OpenAPI 文档；保存 PC 模板内容参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemePcTemplateContentSaveBizFailData")
public class ThemePcTemplateContentSaveBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 请求体不能为空（body 缺失）/ 页面装修内容不合法（config 缺失/空白/非法 JSON/根非数组对象/数组元素非 null 对象/序列化失败）/ 缺少 theme_pc_template_id / theme_pc_template_id 无效（非整数）/ 页面不存在（模板不存在或 company_id 不符）/ 未查询到更新数据（UPDATE/INSERT 影响非 1）", example = "页面装修内容不合法")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
