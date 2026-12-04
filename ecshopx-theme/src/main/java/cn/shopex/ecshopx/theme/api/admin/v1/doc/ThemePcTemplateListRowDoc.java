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
 * 仅 OpenAPI 文档；PC 模板列表行（toRowMap 11 键 + **条件键 template_title_lang/template_description_lang**
 * （语言分表非空译文命中时覆盖主字段并追加单键映射；无译文不追加））。
 */
@Schema(name = "ThemePcTemplateListRow")
public class ThemePcTemplateListRowDoc {

	@Schema(description = "PC 模板ID", example = "201")
	public Long theme_pc_template_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺ID", example = "0")
	public Integer distributor_id;

	@Schema(description = "页面名称（译文命中时覆盖）", example = "PC 首页模板")
	public String template_title;

	@Schema(description = "页面描述（译文命中时覆盖）", example = "默认 PC 首页")
	public String template_description;

	@Schema(description = "页面类型", example = "index")
	public String page_type;

	@Schema(description = "启用状态（1/2）", example = "1")
	public Integer status;

	@Schema(description = "版本号", example = "v1.0.1")
	public String version;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "删除时间（恒 null）")
	public Object deleted_at;

	@Schema(description = "名称语言映射（**条件键**：译文命中时单键 {语言:译文}）", example = "{\"zh-CN\":\"PC 首页模板\"}")
	public java.util.Map<String, Object> template_title_lang;

	@Schema(description = "描述语言映射（条件键同上）", example = "{\"zh-CN\":\"默认 PC 首页\"}")
	public java.util.Map<String, Object> template_description_lang;
}
