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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动亲友列表行（list 元素）。
 * 证据：SQL {@code EmployeePurchaseActivityUsersQueryMapper.xml selectActivityUsers}（10 列：et.name/enterprise_sn、ep.user_id/mobile/account、
 * re.user_id/member_mobile/created/disabled、ag.aggregate_fee）→ {@code EmployeePurchaseActivityUsersService.normalizeRowScalars}（:70-118，
 * disabled 归一 0/1、employee_user_id/relative_user_id/created/aggregate_fee 归一 long）。
 * LEFT JOIN：企业/员工/聚合字段可能为 null。
 */
@Schema(name = "ActivityUsersRow")
public class ActivityUsersRowDoc {

	@Schema(description = "企业名称（LEFT JOIN enterprises.name，可空）", example = "示例企业", nullable = true)
	public String enterprise_name;

	@Schema(description = "企业编号（LEFT JOIN enterprises.enterprise_sn，可空）", example = "ENT001", nullable = true)
	public String enterprise_sn;

	@Schema(description = "员工会员 user_id（employees.user_id，归一 long，可空）", example = "1001", nullable = true)
	public Long employee_user_id;

	@Schema(description = "员工手机号（employees.mobile，可空）", example = "13800000000", nullable = true)
	public String employee_mobile;

	@Schema(description = "员工账号（employees.account，可空）", example = "emp001", nullable = true)
	public String employee_account;

	@Schema(description = "亲友会员 user_id（relatives.user_id，归一 long）", example = "2001")
	public Long relative_user_id;

	@Schema(description = "亲友手机号（relatives.member_mobile）", example = "13900000000")
	public String relative_mobile;

	@Schema(description = "亲友关系创建时间（relatives.created，Unix 秒，归一 long）", example = "1700000000")
	public Long created;

	@Schema(description = "是否禁用（归一 0/1：null→0，true/1→1，其余→0）", example = "0")
	public Integer disabled;

	@Schema(description = "累计消费金额（member_activity_aggregate.aggregate_fee，单位：分，归一 long；无聚合或禁用 → null）", example = "0", nullable = true)
	public Long aggregate_fee;
}