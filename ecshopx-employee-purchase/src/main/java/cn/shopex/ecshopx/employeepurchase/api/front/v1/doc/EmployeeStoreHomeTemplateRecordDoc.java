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
 * 仅 OpenAPI 文档；pages_template_record（PagesTemplateListService.lists 行原样：toRowMap 16 键 + 语言覆盖 3 键 + regionauth_name，恒 20 键；
 * 与 theme admin ThemePagesTemplateListRow 同源；因模块无 theme 依赖在本包重建）。
 */
@Schema(name = "EmployeeStoreHomeTemplateRecord", description = "命中模板完整行（20 键；未命中时外层为 null）")
public class EmployeeStoreHomeTemplateRecordDoc {

	@Schema(description = "模板 id", example = "101")
	public Long pages_template_id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "区域授权 id", example = "0")
	public Long regionauth_id;

	@Schema(description = "店铺 id（0=平台）", example = "0")
	public Integer distributor_id;

	@Schema(description = "模板展示类型标识（语言覆盖）", example = "yykweishop")
	public String template_name;

	@Schema(description = "模板名称（语言覆盖）", example = "默认首页模板")
	public String template_title;

	@Schema(description = "模板预览图 URL", example = "")
	public String template_pic;

	@Schema(description = "模板类型（0/2）", example = "0")
	public Integer template_type;

	@Schema(description = "元素编辑状态", example = "2")
	public Integer element_edit_status;

	@Schema(description = "启用状态（1/2；命中优先 status=1）", example = "1")
	public Integer status;

	@Schema(description = "定时状态", example = "2")
	public Integer timer_status;

	@Schema(description = "定时时间", example = "0")
	public Integer timer_time;

	@Schema(description = "状态修改时间", example = "0")
	public Integer template_status_modify_time;

	@Schema(description = "页面类型（index/distributor_index）", example = "index")
	public String weapp_pages;

	@Schema(description = "模板内容（**字符串**；字面 {} 归一 []）", example = "[]")
	public String template_content;

	@Schema(description = "语言标记", example = "zh-CN")
	public String lang;

	@Schema(description = "模板标识语言映射", example = "{\"zh-CN\":\"yykweishop\"}")
	public java.util.Map<String, String> template_name_lang;

	@Schema(description = "模板名称语言映射", example = "{\"zh-CN\":\"默认首页模板\"}")
	public java.util.Map<String, String> template_title_lang;

	@Schema(description = "模板内容语言映射（{} 归一 []）", example = "{\"zh-CN\":\"[]\"}")
	public java.util.Map<String, Object> template_content_lang;

	@Schema(description = "区域授权名（无 → 空串）", example = "")
	public String regionauth_name;
}
