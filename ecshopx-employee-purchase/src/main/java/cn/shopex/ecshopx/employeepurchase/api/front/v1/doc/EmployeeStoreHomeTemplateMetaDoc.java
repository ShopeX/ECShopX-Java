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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；template_meta（resolvePagesTemplateForStoreHomeRow：picked 行 getOrDefault 摘要）。
 */
@Schema(name = "EmployeeStoreHomeTemplateMeta", description = "命中模板摘要（4 固定键；未命中时外层为 null）")
public class EmployeeStoreHomeTemplateMetaDoc {

	@Schema(description = "模板名称（picked 行原样，缺省空串；语言覆盖后）", example = "默认首页模板")
	public Object template_title;

	@Schema(description = "模板预览图（picked 行原样，缺省空串）", example = "")
	public Object template_pic;

	@Schema(description = "页面类型（picked 行原样，缺省空串；index/distributor_index）", example = "index")
	public Object weapp_pages;

	@Schema(description = "启用状态（picked 行原样，可 null；1 启用/2 停用）", example = "1")
	public Object status;
}
