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
 * 仅 OpenAPI 文档；模板行（PagesTemplateRowMapper.toRowMap，**恒 16 键**；新增/编辑/详情共用）。
 * 新增：element_edit_status=2、timer_status=2、status 首个模板 1 否则 2、timer_time/template_content/lang 未设置为 null。
 */
@Schema(name = "ThemePagesTemplateRow")
public class ThemePagesTemplateRowDoc {

	@Schema(description = "模板ID", example = "101")
	public Long pages_template_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域授权ID（缺省 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "店铺ID（0=平台模板）", example = "0")
	public Integer distributor_id;

	@Schema(description = "模板展示类型标识", example = "default")
	public String template_name;

	@Schema(description = "模板名称", example = "默认首页模板")
	public String template_title;

	@Schema(description = "模板预览图 URL（未传 null）", example = "https://cdn.example.com/tpl/1.png")
	public String template_pic;

	@Schema(description = "模板类型（0=平台 / 2=店铺）", example = "0")
	public Integer template_type;

	@Schema(description = "元素编辑状态（实体默认 2）", example = "2")
	public Integer element_edit_status;

	@Schema(description = "启用状态（1=启用 2=未启用；**公司首个模板自动 1**）", example = "1")
	public Integer status;

	@Schema(description = "定时状态（实体默认 2）", example = "2")
	public Integer timer_status;

	@Schema(description = "定时时间（Unix 秒；新增 null）")
	public Integer timer_time;

	@Schema(description = "启用时间（Unix 秒；首个模板=now，否则 null）", example = "1764892800")
	public Integer template_status_modify_time;

	@Schema(description = "小程序页面标识", example = "index")
	public String weapp_pages;

	@Schema(description = "模板内容（JSON 字符串；新增 null）")
	public String template_content;

	@Schema(description = "语言（新增 null）")
	public String lang;
}
