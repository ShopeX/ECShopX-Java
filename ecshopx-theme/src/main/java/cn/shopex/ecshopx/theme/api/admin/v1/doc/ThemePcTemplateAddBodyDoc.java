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
 * 仅 OpenAPI 文档；新增 PC 模板请求体（**类型化 @FlexibleBody PcTemplateAddRequest DTO，6 键**，未知键忽略）。
 * 必填：page_type（仅 index/custom/product_list，违规均「缺少页面类型」）/template_title（「缺少页面名称」）/template_description（「缺少页面描述」）。
 * version 缺省 v1.0.1；status 缺省 2（**page_type=index 且 status=1 时同店铺已有启用 index 模板 → 422「已有启用的模版」**）；
 * distributor_id 缺省 0（负数钳位 0）。**默认语种写主表标题/描述；非默认语种主表置 null 只写语言分表**。
 * company_id 取 Operator JWT；请求语言取 RequestLangTag。
 */
@Schema(name = "ThemePcTemplateAddBody")
public class ThemePcTemplateAddBodyDoc {

	@Schema(description = "页面名称（**必填非空**（trim）；否则 422「缺少页面名称」）",
			example = "PC 首页模板", requiredMode = Schema.RequiredMode.REQUIRED)
	public String template_title;

	@Schema(description = "页面描述（**必填非空**（trim）；否则 422「缺少页面描述」）",
			example = "默认 PC 首页", requiredMode = Schema.RequiredMode.REQUIRED)
	public String template_description;

	@Schema(description = "页面类型（**必填**，仅 index/custom/product_list；否则 422「缺少页面类型」）",
			example = "index", requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"index", "custom", "product_list"})
	public String page_type;

	@Schema(description = "店铺ID（缺省 0=平台；负数钳位 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "版本号（trim；缺省 v1.0.1）", example = "v1.0.1")
	public String version;

	@Schema(description = "启用状态（1=启用 2=未启用；缺省 2；index+1 同店铺互斥）", example = "2")
	public Integer status;
}
