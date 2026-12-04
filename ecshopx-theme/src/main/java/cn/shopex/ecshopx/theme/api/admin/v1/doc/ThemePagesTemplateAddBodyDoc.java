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
 * 仅 OpenAPI 文档；新增模板请求体（**类型化 @FlexibleBody PagesTemplateAddRequest DTO，6 键**，未知键忽略）。
 * template_title（trim 必填「缺少模板名称」）/template_name（trim 必填「缺少模板展示类型」——文案与键名义互换，实现如此）。
 * weapp_pages 缺省 index；**distributor_id>0 且 weapp_pages=index 时自动改为 distributor_index**；template_type=店铺 2/平台 0。
 * company_id 取 Operator JWT。**公司首个未删除模板自动 status=1（启用）并记启用时间；否则默认 status=2**。
 */
@Schema(name = "ThemePagesTemplateAddBody")
public class ThemePagesTemplateAddBodyDoc {

	@Schema(description = "区域授权ID（可选；缺省 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "店铺ID（可选；缺省 0=平台模板；>0 → template_type=2 且 index 页面自动转 distributor_index）", example = "0")
	public Integer distributor_id;

	@Schema(description = "模板展示类型标识（**必填非空**（trim）；否则 422「缺少模板展示类型」）",
			example = "default", requiredMode = Schema.RequiredMode.REQUIRED)
	public String template_name;

	@Schema(description = "模板名称（**必填非空**（trim）；否则 422「缺少模板名称」）",
			example = "默认首页模板", requiredMode = Schema.RequiredMode.REQUIRED)
	public String template_title;

	@Schema(description = "模板预览图 URL（可选）", example = "https://cdn.example.com/tpl/1.png")
	public String template_pic;

	@Schema(description = "小程序页面标识（trim；缺省 index；店铺模板 index → distributor_index）", example = "index")
	public String weapp_pages;
}
