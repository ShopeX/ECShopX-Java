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
 * 仅 OpenAPI 文档；编辑 PC 模板业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemePcTemplateEditBizFailData")
public class ThemePcTemplateEditBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 请求体不能为空 / 缺少theme_pc_template_id / 模板页面不存在 / 启用状态不合法（非 0/1/2）/ 已有启用的模版（index+1 互斥）/ 未查询到更新数据（UPDATE 影响非 1/回读失败）；**body 类型不匹配 convertValue 异常 → 真实 500**",
			example = "启用状态不合法")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
