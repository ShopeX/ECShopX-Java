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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；权限菜单树节点（顶层与 children 子节点同一基底），对应
 * {@code PermissionShopMenuTreeService.toSnakeRow + enrichShopMenuNames + buildTreeLevel} 与
 * {@code RolesPermissionQueryService.getPermission} 后处理实际写入的全部键。
 * 自引用 children 用 {@code List<Object>} + {@code @ArraySchema(ref)} 表达，避免 Jackson/springdoc 栈溢出。
 * 公司不存在/过期时 data 退化为单键节点 {@code [{"url":"/login"}]}（仅 url 键）。
 */
@Schema(
		name = "CompanysPermissionMenuNode",
		description = "权限菜单树节点。15 个 snake 基底键 + name_lang + level 恒有；"
				+ "children/isChildrenMenu/menu_type/is_super 条件出现（见各字段说明）。"
				+ "公司不存在/过期退化形态仅 1 键 url=\"/login\"。")
public class CompanysPermissionMenuNodeDoc {

	@Schema(description = "菜单 ID（shop_menu.shopmenu_id）", example = "682")
	public Long shopmenu_id;

	@Schema(description = "公司 ID（0=通用菜单；公司无自定义菜单时回退 0）", example = "0")
	public Integer company_id;

	@Schema(description = "菜单名称（DB 原值；请求语言译文非空时被覆盖）", example = "商品")
	public String name;

	@Schema(description = "前端路由 URL（如 /shopadmin/entity；退化形态固定 /login）", example = "/shopadmin/entity")
	public String url;

	@Schema(description = "排序值（可 null；pid asc, sort asc 排序）", example = "1", nullable = true)
	public Integer sort;

	@Schema(description = "是否菜单项（可 null）", example = "true", nullable = true)
	public Boolean is_menu;

	@Schema(description = "父菜单 ID（顶层=0）", example = "0")
	public Long pid;

	@Schema(description = "路由别名集（换行分隔字符串；null/空白→null）", example = "entity.list\nentity.info", nullable = true)
	public String apis;

	@Schema(description = "图标（可 null）", example = "shopping-bag", nullable = true)
	public String icon;

	@Schema(description = "是否显示（进入树的节点必为 truthy）", example = "true")
	public Boolean is_show;

	@Schema(description = "菜单别名（shop_menu.alias_name；可 null；角色分支按此匹配）", example = "entity", nullable = true)
	public String alias_name;

	@Schema(description = "菜单版本（1平台/2IT/3店铺/4供应商/5经销商/6商户；version query 存在时强制 3）", example = "3")
	public Integer version;

	@Schema(description = "是否禁用（查询条件 disabled=false，实际恒 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000", nullable = true)
	public Integer updated;

	@Schema(
			description = "多语言名称映射：固定键 zh-CN→DB 原始 name（null 时空串）；"
					+ "请求语言译文非空时追加 1 键（规范 tag：zh-CN/en-CN/ar-SA，其他语言原样 trim 透传）→译文；最多 2 键",
			example = "{\"zh-CN\":\"商品\",\"en-CN\":\"Goods\"}")
	public Map<String, String> name_lang;

	@Schema(description = "层级（顶层=1，每嵌套一层 +1；无硬性深度上限，种子数据 2 层）", example = "1")
	public Integer level;

	@Schema(
			description = "子节点数组（条件键）：有可见子节点→非空；version query 存在（非空且≠\"0\"）时空数组也保留；"
					+ "否则空 children 键被移除。元素与本节点同构（自引用以 ref 表达）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/CompanysPermissionMenuNode"))
	public List<Object> children;

	@Schema(
			description = "子级是否含菜单项（条件键，camelCase）：仅 is_show truthy 且 children 非空时写入；"
					+ "值=任一直接子节点 is_menu truthy",
			example = "true")
	public Boolean isChildrenMenu;

	@Schema(
			description = "菜单类型标签（条件键）：仅 level 1-3 节点写入；来自 shop_menu_rel_type，"
					+ "无记录默认 [\"all\"]；level≥4 无此键")
	@ArraySchema(
			schema =
					@Schema(
							type = "string",
							allowableValues = {"all", "b2c", "platform", "standard", "in_purchase"}))
	public List<String> menu_type;

	@Schema(
			description = "超管权限标记（条件键）：仅第 2 层 url=/setting/operatorlogs 节点写入，恒 \"Y\"；"
					+ "operatorType≠admin 时该节点随即被移除，故仅 admin 可见",
			example = "Y")
	public String is_super;
}