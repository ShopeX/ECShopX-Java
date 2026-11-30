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
 * 仅 OpenAPI 文档；创建企业员工角色请求体，对应 DTO {@code CreateDataRoleRequest}
 * （role_name/role_source/permission 三键，@JsonIgnoreProperties 忽略未知键）。
 * 服务侧校验：role_name 空白「角色名称不能为空」；permission null/空「permission 不能为空」；
 * permission 缺 shopmenu_alias_name 或其值 null「请选中角色菜单权限」。
 * role_source 双通道：body 非空白优先，其次 query，缺省 platform。
 */
@Schema(
		name = "CompanysRolesManagementCreateBody",
		description = "创建企业员工角色请求体（role_name/permission 必填；@FlexibleBody 缺省 required=true，空体报「请求体不能为空」）")
public class CompanysRolesManagementCreateBodyDoc {

	@Schema(description = "角色名称（必填；null/空白「角色名称不能为空」422；非默认语种时主表占位空串，译文写 common_lang_mod）",
			example = "运营专员", requiredMode = Schema.RequiredMode.REQUIRED)
	public String role_name;

	@Schema(description = "角色平台来源（可选；body 非空白优先于 query role_source，缺省 platform；platform 平台 / distributor 店铺管理）",
			example = "platform")
	public String role_source;

	@Schema(
			description = "权限 payload（必填；null/空 Map「permission 不能为空」422；**必含键 shopmenu_alias_name**"
					+ "（菜单别名集：字符串数组或单值，缺失/null「请选中角色菜单权限」422）；其余键自由透传，整体 JSON 序列化存 DB；"
					+ "序列化失败「权限数据格式错误」422）",
			example = "{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Map<String, Object> permission;
}