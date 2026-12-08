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

package cn.shopex.ecshopx.companys.api.pos.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；POS 账号角色及权限成功信封（**标准 ApiResult**，companys pos
 * PosAuthController.me → PosMeService.me → PosPermissionMatrix）。
 *
 * <p>data 恒 **14 键**（id/employee_no/name/mobile/email/role/role_name/company_id/
 * distributor_id/shop_code/shop_name/status/permissions/doc_policy）。
 * **与登录不同：这里返回 mobile 与 email**（null → 空串）。
 *
 * <p>门店字段：仅当 company_id 非空且 distributor_id>0 时查 distribution_distributor；
 * **查不到或跳过查询 → shop_code/shop_name 为空串**（不报错、不校验 is_valid）。
 *
 * <p>permissions 恒 8 个固定布尔键（顺序固定）：store_manager 全 true；
 * supervisor 除 store_setting 外全 true；clerk 仅 cashier/shift_handover/member_query 为 true；
 * **其它角色全 false**。
 *
 * <p>doc_policy 恒 2 键：view 恒 store_all；operate 为 clerk→own_only，其它→store_all。
 *
 * <p>副作用：无（只读账号表与门店表）。
 */
@Schema(
		name = "CompanysPosMeSuccessEnvelope",
		description = "POS 角色权限成功信封（标准 ApiResult；data 恒 14 键）")
public class CompanysPosMeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "当前 POS 账号资料与权限（恒 14 键）")
	public CompanysPosMeDataDoc data;

	@Schema(name = "CompanysPosMeData", description = "POS 账号资料与权限（14 键）")
	public static class CompanysPosMeDataDoc {

		@Schema(description = "POS 账号主键 id", example = "12")
		public Long id;

		@Schema(description = "员工号（null → 空串）", example = "A01")
		public String employee_no;

		@Schema(description = "姓名（null → 空串）", example = "张三")
		public String name;

		@Schema(description = "手机号（**本端点返回**；null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "邮箱（**本端点返回**；null → 空串）", example = "clerk@example.com")
		public String email;

		@Schema(
				description = "角色码（库中原值；null → 空串）",
				example = "clerk",
				allowableValues = {"store_manager", "supervisor", "clerk"})
		public String role;

		@Schema(
				description = "角色名（store_manager→店长、supervisor→主管、clerk→店员；**其它角色原样返回角色码**）",
				example = "店员")
		public String role_name;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "归属门店 distributor_id", example = "1024")
		public Long distributor_id;

		@Schema(description = "门店编码（**未查到门店 → 空串**）", example = "S001")
		public String shop_code;

		@Schema(description = "门店名称（**未查到门店 → 空串**）", example = "南京西路店")
		public String shop_name;

		@Schema(description = "账号状态（**能返回成功即恒 enabled**）", example = "enabled")
		public String status;

		@Schema(description = "权限矩阵（恒 8 个布尔键）")
		public CompanysPosMePermissionsDoc permissions;

		@Schema(description = "单据策略（恒 2 键）")
		public CompanysPosMeDocPolicyDoc doc_policy;
	}

	@Schema(
			name = "CompanysPosMePermissions",
			description = "POS 权限矩阵（8 键，顺序固定；store_manager 全 true，supervisor 除 store_setting 外全 true，"
					+ "clerk 仅 cashier/shift_handover/member_query 为 true，其它角色全 false）")
	public static class CompanysPosMePermissionsDoc {

		@Schema(description = "收银（clerk 也为 true）", example = "true")
		public Boolean cashier;

		@Schema(description = "退货（clerk 为 false）", example = "false")
		public Boolean refund;

		@Schema(description = "日结（clerk 为 false）", example = "false")
		public Boolean day_close;

		@Schema(description = "交接班（clerk 也为 true）", example = "true")
		public Boolean shift_handover;

		@Schema(description = "会员查询（clerk 也为 true）", example = "true")
		public Boolean member_query;

		@Schema(description = "库存盘点（clerk 为 false）", example = "false")
		public Boolean stock_check;

		@Schema(description = "报表（clerk 为 false）", example = "false")
		public Boolean report;

		@Schema(description = "门店设置（**仅 store_manager 为 true**）", example = "false")
		public Boolean store_setting;
	}

	@Schema(name = "CompanysPosMeDocPolicy", description = "POS 单据策略（view/operate）")
	public static class CompanysPosMeDocPolicyDoc {

		@Schema(description = "查看范围（**恒 store_all**）", example = "store_all")
		public String view;

		@Schema(
				description = "操作范围（clerk→own_only；其它角色→store_all）",
				example = "own_only",
				allowableValues = {"own_only", "store_all"})
		public String operate;
	}
}