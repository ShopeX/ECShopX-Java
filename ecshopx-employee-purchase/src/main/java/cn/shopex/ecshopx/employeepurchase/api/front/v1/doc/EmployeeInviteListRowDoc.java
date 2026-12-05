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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；邀请亲友行（enrichRow 基础 11 键；会员信息命中追加 username/avatar/limit_fee/used_limitfee/left_fee = 16 键；算费异常时三额度归 0）。disabled 归一 0/1 Integer；distributor_id/employee_id null → 0。
 */
@Schema(name = "EmployeeInviteListRow")
public class EmployeeInviteListRowDoc {

	@Schema(description = "亲友行 id", example = "9")
	public Long id;

	@Schema(description = "企业（租户）id", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id（null → 0）", example = "1")
	public Integer distributor_id;

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "亲友会员 id", example = "102")
	public Long user_id;

	@Schema(description = "亲友绑定手机号", nullable = true)
	public String member_mobile;

	@Schema(description = "活动 id", example = "5")
	public Long activity_id;

	@Schema(description = "员工行 id（null → 0）", example = "8")
	public Long employee_id;

	@Schema(description = "邀请人员工会员 id", example = "101")
	public Long employee_user_id;

	@Schema(description = "创建时间（秒，DESC 排序键）", example = "1767225600")
	public Integer created;

	@Schema(description = "禁用（0/1）", example = "0")
	public Integer disabled;

	@Schema(description = "会员名（**仅会员信息命中时出现**；null → 空串）", example = "李四")
	public String username;

	@Schema(description = "头像（仅命中时出现；null → 空串）", example = "https://cdn.example.com/a.png")
	public String avatar;

	@Schema(description = "亲友额度上限（分；仅命中时出现；算费异常 0）", example = "50000")
	public Integer limit_fee;

	@Schema(description = "亲友已用额度（分；仅命中时出现）", example = "10000")
	public Long used_limitfee;

	@Schema(description = "亲友剩余额度（分；仅命中时出现）", example = "40000")
	public Integer left_fee;
}
