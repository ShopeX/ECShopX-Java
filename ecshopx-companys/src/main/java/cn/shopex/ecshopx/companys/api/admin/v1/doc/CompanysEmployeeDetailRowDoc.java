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

/**
 * 仅 OpenAPI 文档；企业员工详情行，对应 {@code EmployeeManagementDetailService.getInfoData}：
 * toRow 24 键 + role_data + self_delivery_staff 条件 7 键（distributor_id/shop_id/staff_attribute/staff_no/
 * staff_type/payment_method/payment_fee；created/updated 被覆盖）= 32 键上限；
 * username/contact/split_ledger_info 按 country_code 语言从 outside 多语言表覆盖。
 */
@Schema(name = "CompanysEmployeeDetailRow", description = "员工详情行（25 键 + 自配条件 7 键 = 32 上限）")
public class CompanysEmployeeDetailRowDoc {

	@Schema(description = "员工账号 id", example = "2")
	public Long operator_id;

	@Schema(description = "手机号（本接口明文输出）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "登录名", nullable = true)
	public String login_name;

	@Schema(description = "密码（库值原样输出）", nullable = true)
	public String password;

	@Schema(description = "eid", nullable = true)
	public String eid;

	@Schema(description = "passport uid", nullable = true)
	public String passport_uid;

	@Schema(description = "账号类型（admin/staff/distributor/dealer/merchant/supplier/self_delivery_staff 等）", example = "staff")
	public String operator_type;

	@Schema(description = "门店 id 集合（库 JSON 数组解析；非数组/非法/空串 null；空数组 []）", nullable = true, example = "[]")
	public Object shop_ids;

	@Schema(description = "店铺 id 集合（库 JSON 数组解析，元素含 distributor_id；非数组/非法 null）", nullable = true,
			example = "[{\"distributor_id\":12}]")
	public Object distributor_ids;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "姓名（多语言覆盖）", nullable = true, example = "张三")
	public String username;

	@Schema(description = "头像", nullable = true)
	public String head_portrait;

	@Schema(description = "区域授权 id", nullable = true, example = "0")
	public Long regionauth_id;

	@Schema(description = "分账配置（多语言覆盖；库值原样字符串）", nullable = true)
	public String split_ledger_info;

	@Schema(description = "联系人（多语言覆盖）", nullable = true)
	public String contact;

	@Schema(description = "是否禁用", nullable = true, example = "false")
	public Boolean is_disable;

	@Schema(description = "adapay 开户时间（字符串）", nullable = true)
	public String adapay_open_account_time;

	@Schema(description = "经销商父账号 id（字符串）", nullable = true)
	public String dealer_parent_id;

	@Schema(description = "是否经销商主账号", nullable = true, example = "true")
	public Boolean is_dealer_main;

	@Schema(description = "创建时间（Unix 秒；自配员工行存在时被其值覆盖）", nullable = true, example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；自配覆盖同上）", nullable = true, example = "1700000000")
	public Integer updated;

	@Schema(description = "商户 id", nullable = true, example = "0")
	public Long merchant_id;

	@Schema(description = "是否商户主账号", nullable = true, example = "false")
	public Boolean is_merchant_main;

	@Schema(description = "是否店铺主账号", nullable = true, example = "false")
	public Boolean is_distributor_main;

	@ArraySchema(
			schema = @Schema(implementation = CompanysEmployeeRoleRowDoc.class),
			arraySchema = @Schema(description = "角色列表（8 键；role_id 升序；distributor 非主账号仅首店铺匹配角色；无 []）"))
	public List<CompanysEmployeeRoleRowDoc> role_data;

	// ── self_delivery_staff 条件键（自配员工行存在且字段非 null 才出现）──

	@Schema(description = "店铺 id（条件键：self_delivery_staff）", example = "12")
	public Integer distributor_id;

	@Schema(description = "门店 id（条件键：self_delivery_staff）", example = "0")
	public Integer shop_id;

	@Schema(description = "员工属性（条件键：self_delivery_staff）", nullable = true)
	public String staff_attribute;

	@Schema(description = "员工编号（条件键：self_delivery_staff）", nullable = true)
	public String staff_no;

	@Schema(description = "员工类型（条件键：self_delivery_staff）", nullable = true)
	public String staff_type;

	@Schema(description = "结算方式（条件键：self_delivery_staff）", nullable = true)
	public String payment_method;

	@Schema(description = "结算费用（条件键：self_delivery_staff）", nullable = true)
	public Integer payment_fee;

	@Schema(name = "CompanysEmployeeRoleRow", description = "员工角色行（8 键）")
	public static class CompanysEmployeeRoleRowDoc {

		@Schema(description = "角色 id", example = "3")
		public Long role_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "店铺 id（0 平台角色）", nullable = true, example = "0")
		public Long distributor_id;

		@Schema(description = "角色名称", nullable = true, example = "运营")
		public String role_name;

		@Schema(description = "角色来源（缺省 platform）", example = "platform")
		public String role_source;

		@Schema(description = "权限 payload（库 JSON 解析回对象；空/非法 null；键名由角色权限配置决定）", nullable = true,
				example = "{\"account.list\":true}")
		public Object permission;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer updated;
	}
}