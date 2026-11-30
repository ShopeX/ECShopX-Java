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
 * 仅 OpenAPI 文档；获取角色详情成功信封，对应
 * {@code ApiResult.ok(RolesManagementDetailService.getDataInfo(...))}（返回类型 Object）：
 * 命中 → data 为单行对象恒 9 键（buildDetailRow，**无 permission_tree**，与列表行不同）；
 * role_id 空白/非数字/无匹配 → data 为 **[] 空数组**（非错误）。
 */
@Schema(name = "CompanysRolesManagementInfoSuccessEnvelope")
public class CompanysRolesManagementInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "角色详情：命中为单行对象（恒 9 键，CompanysRolesManagementInfoRow）；"
					+ "role_id 空白/非数字/无匹配为 [] 空数组（非错误）",
			oneOf = {CompanysRolesManagementInfoRowDoc.class})
	public Object data;

	@Schema(name = "CompanysRolesManagementInfoRow")
	public static class CompanysRolesManagementInfoRowDoc {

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
				description = "权限 payload（DB permission 列 JSON 解码：null/空串→null；合法 JSON→对象/数组/标量；非法 JSON→原样字符串）",
				example = "{\"shopmenu_alias_name\":[\"entity\",\"order.list\"]}", nullable = true)
		public Object permission;
	}
}