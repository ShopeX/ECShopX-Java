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
 * 仅 OpenAPI 文档；获取角色列表成功信封，对应
 * {@code ApiResult.ok(RolesManagementListService.getDataList(...))}：data 恒 2 键 total_count/list。
 * 行 9 固定键 + 条件 permission_tree（is_decode_permission 开启且 permission 解码为非空 Map 且含
 * 非空 shopmenu_alias_name 时附菜单树，节点与权限详情树同构，复用 CompanysPermissionMenuNode）。
 * role_id 升序；distributor 运营类型额外按 JWT distributor_id 过滤。
 */
@Schema(name = "CompanysRolesManagementListSuccessEnvelope")
public class CompanysRolesManagementListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页列表（恒 2 键，CompanysRolesManagementListData）")
	public CompanysRolesManagementListDataDoc data;

	@Schema(name = "CompanysRolesManagementListData")
	public static class CompanysRolesManagementListDataDoc {

		@Schema(description = "过滤条件下总条数（Long，Page 计数）", example = "2")
		public Long total_count;

		@Schema(description = "角色行数组（role_id 升序；空结果 []）")
		public List<CompanysRolesManagementListRowDoc> list;
	}

	@Schema(name = "CompanysRolesManagementListRow")
	public static class CompanysRolesManagementListRowDoc {

		@Schema(description = "角色 ID（companys_roles.role_id）", example = "1")
		public Long role_id;

		@Schema(description = "公司 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（null 归 0；0=平台添加的店铺角色）", example = "0")
		public Long distributor_id;

		@Schema(description = "角色名称（非默认语种时译文非空则覆盖 DB 原值）", example = "运营专员")
		public String role_name;

		@Schema(description = "角色平台来源（platform 平台角色 / distributor 店铺管理角色）", example = "platform")
		public String role_source;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000", nullable = true)
		public Integer updated;

		@Schema(
				description = "角色名称多语言映射（common_lang_mod 非空译文按 locale；恒补 zh-CN→DB 原名[null 时空串]）",
				example = "{\"zh-CN\":\"运营专员\",\"en-CN\":\"Operator\"}")
		public Map<String, String> role_name_lang;

		@Schema(
				description = "权限 payload（DB permission 列 JSON 解码：null/空串→null；合法 JSON→对象/数组/标量；"
						+ "非法 JSON→原样字符串。对象形态含 shopmenu_alias_name 别名集）",
				example = "{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}", nullable = true)
		public Object permission;

		@Schema(
				description = "权限菜单树（条件键）：仅 is_decode_permission 开启（缺省开启）且 permission 解码为非空 Map "
						+ "且含非空 shopmenu_alias_name 时附；按 role_source 取菜单版本（platform=1/其余=3）别名闭包构树；"
						+ "节点与权限详情树同构（CompanysPermissionMenuNode）")
		@ArraySchema(schema = @Schema(ref = "#/components/schemas/CompanysPermissionMenuNode"))
		public List<Object> permission_tree;
	}
}