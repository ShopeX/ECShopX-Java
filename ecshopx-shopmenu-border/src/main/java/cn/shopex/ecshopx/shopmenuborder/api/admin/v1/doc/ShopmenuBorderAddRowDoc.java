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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增平台菜单成功 data（shopMenuToSnakeMap，**恒 15 键**，INSERT 后实体字段）。
 */
@Schema(name = "ShopmenuBorderAddRow")
public class ShopmenuBorderAddRowDoc {

	@Schema(description = "菜单ID（指定或自增）", example = "101")
	public Long shopmenu_id;

	@Schema(description = "公司ID（恒 0）", example = "0")
	public Integer company_id;

	@Schema(description = "菜单名称（**非默认语种创建时为 null**（仅写多语言表））", example = "商品管理")
	public String name;

	@Schema(description = "菜单 URL（未提供为 null）", example = "/goods")
	public String url;

	@Schema(description = "排序", example = "1")
	public Integer sort;

	@Schema(description = "是否菜单项", example = "true")
	public Boolean is_menu;

	@Schema(description = "父菜单ID", example = "0")
	public Long pid;

	@Schema(description = "关联 API 串（未提供为 null）", example = "goods.list,goods.get")
	public String apis;

	@Schema(description = "图标（未提供为 null）", example = "goods")
	public String icon;

	@Schema(description = "是否显示", example = "true")
	public Boolean is_show;

	@Schema(description = "路由别名", example = "goods.manage")
	public String alias_name;

	@Schema(description = "菜单版本", example = "1")
	public Integer version;

	@Schema(description = "是否禁用", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，=created）", example = "1700000000")
	public Integer updated;
}
