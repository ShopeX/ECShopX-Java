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
import java.util.List;

/**
 * 仅 OpenAPI 文档；更改企业员工信息请求体，镜像运行时 DTO {@code EmployeeUpdateRequest}
 * （{@code @FlexibleBody EmployeeUpdateRequest}；@JsonIgnoreProperties(ignoreUnknown=true) 未知键忽略；
 * body 缺省按空 DTO）。证据：{@code EmployeeController.updateData} →
 * {@code EmployeeUpdateOrchestrationService.execute} → {@code EmployeeService.updateOperatorStaff}。
 */
@Schema(
		name = "CompanysEmployeeUpdateBody",
		description =
				"更改员工请求体（15 键均可选，null 键不更新；operator_type=self_delivery_staff 时 5 个配送员键必填；"
						+ "distributor JWT 忽略 distributor_ids；未知键忽略）")
public class CompanysEmployeeUpdateBodyDoc {

	@Schema(description = "姓名（非 null 即传入；落库仅非空白生效）", example = "张三")
	public String username;

	@Schema(description = "登录名（**库中已有登录名时忽略本键**；eid 非空/自配账号跳过查重；变更查重「该账号名已被使用」）", example = "staff01")
	public String login_name;

	@Schema(description = "手机号（非空白且变更时按 operator_type 维度查重「该手机号已被使用」；落库仅非空白生效）", example = "13800138000")
	public String mobile;

	@Schema(description = "头像 URL（落库仅非空白生效）")
	public String head_portrait;

	@Schema(
			description = "密码（非空白才生效：须 ≥8 位、无空白/中文、数字/字母/特殊字符至少两类组合，"
					+ "否则「密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成」HTTP 200+422；bcrypt 落库）",
			example = "abcd1234")
	public String password;

	@Schema(description = "角色 id 数组（非 null 时**删除重建全部角色绑定**；[] 清空；distributor JWT 非主账号改 distributor 时至少 1 个）",
			example = "[\"3\"]")
	public List<String> role_id;

	@Schema(
			description = "店铺关联数组（元素 {distributor_id,name}；按 distributor_id 去重保首；"
					+ "**distributor JWT 忽略本键**；平台改 distributor 时逐店查主账号冲突「店铺【{name}】已经有超级管理员！」"
					+ "并置 is_distributor_main=1；自配 platform 类型自动追加自营店）",
			example = "[{\"distributor_id\":12,\"name\":\"示例店铺\"}]")
	public List<Object> distributor_ids;

	@Schema(description = "门店 id 数组（非 null 即 JSON 序列化落库）", example = "[1]")
	public List<Object> shop_ids;

	@Schema(
			description = "账号类型（**仅用于编排分支，不改库中 operator_type**；distributor/self_delivery_staff 触发对应校验）",
			example = "self_delivery_staff")
	public String operator_type;

	@Schema(description = "区域授权 id（**缺省强制写 0**；非 null 原值落库）", example = "0")
	public Long regionauth_id;

	@Schema(description = "配送员类型（operator_type=self_delivery_staff 时必填，空报「配送员类型必填」；platform 追加自营店铺关联）",
			example = "distributor")
	public String staff_type;

	@Schema(description = "配送员编号（self_delivery_staff 必填「配送员编号必填」；公司内除自身外重名报「配送员编号已存在！」）", example = "SD001")
	public String staff_no;

	@Schema(description = "配送员属性（self_delivery_staff 必填「配送员属性必填」）", example = "full_time")
	public String staff_attribute;

	@Schema(description = "结算方式（self_delivery_staff 必填「结算方式必填」）", example = "monthly")
	public String payment_method;

	@Schema(description = "结算费用（元；self_delivery_staff 必填「结算费用必填」；×100 取整存分）", example = "100")
	public Number payment_fee;
}