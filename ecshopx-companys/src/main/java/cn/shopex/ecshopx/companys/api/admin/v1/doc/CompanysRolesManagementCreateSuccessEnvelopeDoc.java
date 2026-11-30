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

/**
 * 仅 OpenAPI 文档；创建企业员工角色成功信封，对应
 * {@code ApiResult.ok(DataRoleCreateService.create(...))}：data 为新建角色行恒 8 键（toColumnNamesData）。
 * permission 为 DB JSON 串解码（合法 JSON→对象/数组/标量，非法→原样串）；
 * 非默认语种创建时 role_name 主表占位空串（译文在 common_lang_mod）。
 */
@Schema(name = "CompanysRolesManagementCreateSuccessEnvelope")
public class CompanysRolesManagementCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建角色行（恒 8 键，CompanysRolesManagementCreateData）")
	public CompanysRolesManagementCreateDataDoc data;

	@Schema(name = "CompanysRolesManagementCreateData")
	public static class CompanysRolesManagementCreateDataDoc {

		@Schema(description = "角色 ID（自增）", example = "1")
		public Long role_id;

		@Schema(description = "公司 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（distributor 运营类型取 JWT distributor_id，否则 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "角色名称（非默认语种创建时主表占位空串）", example = "运营专员")
		public String role_name;

		@Schema(description = "角色平台来源（platform / distributor）", example = "platform")
		public String role_source;

		@Schema(description = "权限 payload（DB JSON 解码：对象/数组/标量；非法 JSON 原样串）",
				example = "{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}")
		public Object permission;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
	}
}