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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增表单模板业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceFormTemplateCreateBizFailData")
public class SelfserviceFormTemplateCreateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：请求体不能为空 / tem_name必填 / tem_type必填 / content必填 / content JSON 无效 /"
			+ " key_index JSON 无效 / status 无效（非整数）/ company_id 无效 / 创建表单模板失败（序列化失败/ID 未回填）",
			example = "tem_name必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
