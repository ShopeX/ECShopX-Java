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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；更新企业员工角色请求体，对应 DTO {@code UpdateDataRoleRequest}
 * （role_id/role_name/role_source/permission 四键，@JsonIgnoreProperties 忽略未知键）。
 * role_id 双通道：body 非 null 优先，其次 query role_id；两者皆无「未查询到更新数据」422；
 * 解析后须与 path role_id 一致（否则「role_id 与路径不一致」422）。
 * permission 必填且必含 shopmenu_alias_name；role_name 可选（有效值才更新主表）。
 */
@Schema(
		name = "CompanysRolesManagementUpdateBody",
		description = "更新企业员工角色请求体（permission 必填；role_id 可经等价 query 提供；@FlexibleBody 缺省 required=true）")
public class CompanysRolesManagementUpdateBodyDoc {

	@Schema(
			description = "角色 ID（body 非 null 优先于 query role_id；两者皆无「未查询到更新数据」422；"
					+ "解析失败「role_id 格式错误」/≤0「role_id 无效」/与 path 不一致「role_id 与路径不一致」422）",
			example = "1")
	public Object role_id;

	@Schema(description = "角色名称（可选；有效值才更新主表；非默认语种时主表不写 role_name，译文走 common_lang_mod）",
			example = "运营专员")
	public String role_name;

	@Schema(description = "角色平台来源（可选；body 非空白优先于 query role_source，缺省 platform）", example = "platform")
	public String role_source;

	@Schema(
			description = "权限 payload（必填；null/空 Map「permission 不能为空」422；**必含键 shopmenu_alias_name**"
					+ "（字符串数组或单值），缺失/null「请选中角色菜单权限」422；其余键自由透传；序列化失败「权限数据格式错误」422）",
			example = "{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Map<String, Object> permission;
}