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
 * 仅 OpenAPI 文档；平台菜单树节点（toSnakeRow 15 + level/isChildrenMenu（有子级时）/menu_type（深度≤2）
 * + 条件键 children/name_lang；**无 parent_name**；isChildrenMenu 仅当有子级时写入）。
 * children 为自相似结构（禁自引用，以 List<Object>+真实样例表达，见字段说明）。仅 is_show 真值的行进入树。
 */
@Schema(name = "ShopmenuBorderGetTreeNode")
public class ShopmenuBorderGetTreeNodeDoc {

	@Schema(description = "菜单ID", example = "101")
	public Long shopmenu_id;

	@Schema(description = "公司ID（**恒 0**，平台级菜单）", example = "0")
	public Integer company_id;

	@Schema(description = "菜单名称（请求语言译文非空时覆盖）", example = "商品管理")
	public String name;

	@Schema(description = "菜单 URL", example = "/goods")
	public String url;

	@Schema(description = "排序（升序）", example = "1")
	public Integer sort;

	@Schema(description = "是否菜单项", example = "true")
	public Boolean is_menu;

	@Schema(description = "父菜单ID（0=顶级）", example = "0")
	public Long pid;

	@Schema(description = "关联 API 串", example = "goods.list,goods.get")
	public String apis;

	@Schema(description = "图标", example = "goods")
	public String icon;

	@Schema(description = "是否显示（**false 的行仍出现在 list，但不进入 tree 且不递归子级**）", example = "true")
	public Boolean is_show;

	@Schema(description = "路由别名", example = "goods.manage")
	public String alias_name;

	@Schema(description = "菜单版本", example = "1")
	public Integer version;

	@Schema(description = "是否禁用（查询已过滤 disabled=false，恒 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "名称多语言映射（**条件键**：请求语言译文非空时 {语言标签:译文}；无译文缺失）",
			example = "{\"zh-CN\":\"商品管理\"}")
	public java.util.Map<String, String> name_lang;

	@Schema(description = "层级（**list 行恒有**；顶级=1，逐层 +1；tree 节点同规则）", example = "1")
	public Integer level;

	@Schema(description = "是否有菜单子级（子节点任一 is_menu 真值 → true；无子级 false）", example = "false")
	public Boolean isChildrenMenu;

	@Schema(description = "菜单类型名数组（shop_menu_rel_type 关联映射：all/b2c/platform/standard/in_purchase；无关联默认 [\"all\"]）",
			example = "[\"all\"]")
	public java.util.List<String> menu_type;

	@Schema(description = "子节点数组（**条件键**：is_show 真值且存在子行时；元素形状同树节点（19 键基础 + 条件键 children/name_lang），**文档 schema 禁止自引用，此处以 Object 数组表达**，字段集与本 schema 一致；menu_type 仅深度≤2 的节点写入）",
			example = "[{\"shopmenu_id\":102,\"company_id\":0,\"name\":\"商品列表\",\"url\":\"/goods/list\",\"sort\":1,\"is_menu\":true,\"pid\":101,\"apis\":\"goods.list\",\"icon\":\"\",\"is_show\":true,\"alias_name\":\"goods.list\",\"version\":1,\"disabled\":false,\"created\":1700000000,\"updated\":1700000000,\"level\":2,\"isChildrenMenu\":false,\"menu_type\":[\"all\"]}]")
	public java.util.List<Object> children;
}
