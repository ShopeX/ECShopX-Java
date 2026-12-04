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
 * 仅 OpenAPI 文档；模板列表行（toRowMap 16 键 + 语言覆盖恒追加 template_name_lang/template_title_lang/template_content_lang 三键
 * + regionauth_name（当前公司 regionauth 查询，缺失空串）→ **恒 20 键**）。
 * template_content 保留**字符串**形态（字面量 {} 归一为 "[]"，含语言映射同步归一）；语言覆盖为列表口径（不限 module_name）。
 */
@Schema(name = "ThemePagesTemplateListRow")
public class ThemePagesTemplateListRowDoc {

	@Schema(description = "模板ID", example = "101")
	public Long pages_template_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域授权ID", example = "0")
	public Long regionauth_id;

	@Schema(description = "店铺ID（0=平台）", example = "0")
	public Integer distributor_id;

	@Schema(description = "模板展示类型标识（语言覆盖）", example = "default")
	public String template_name;

	@Schema(description = "模板名称（语言覆盖）", example = "默认首页模板")
	public String template_title;

	@Schema(description = "模板预览图 URL")
	public String template_pic;

	@Schema(description = "模板类型（0/2）", example = "0")
	public Integer template_type;

	@Schema(description = "元素编辑状态", example = "2")
	public Integer element_edit_status;

	@Schema(description = "启用状态（1/2）", example = "1")
	public Integer status;

	@Schema(description = "定时状态", example = "2")
	public Integer timer_status;

	@Schema(description = "定时时间（可 null）")
	public Integer timer_time;

	@Schema(description = "启用时间（可 null）", example = "1764892800")
	public Integer template_status_modify_time;

	@Schema(description = "小程序页面标识", example = "index")
	public String weapp_pages;

	@Schema(description = "装修内容（**字符串**；字面量 {} 归一为 \"[]\"；可 null）", example = "[]")
	public String template_content;

	@Schema(description = "语言")
	public String lang;

	@Schema(description = "模板标识语言映射（恒单键 {语言:文本}）", example = "{\"zh-CN\":\"default\"}")
	public java.util.Map<String, String> template_name_lang;

	@Schema(description = "模板名称语言映射（恒单键）", example = "{\"zh-CN\":\"默认首页模板\"}")
	public java.util.Map<String, String> template_title_lang;

	@Schema(description = "装修内容语言映射（恒单键；{} 归一 \"[]\"；值可 null）", example = "{\"zh-CN\":\"[]\"}")
	public java.util.Map<String, Object> template_content_lang;

	@Schema(description = "区域授权名称（当前公司查询；ID≤0/查无 → 空串）", example = "")
	public String regionauth_name;
}
