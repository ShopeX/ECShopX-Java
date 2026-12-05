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
 * 仅 OpenAPI 文档；用户内购活动列表行（UNION SQL 33 列 snake + status_desc/passphrase_user_verified 恒 2 + 条件 fee = 35 固定键 + 条件 fee）。员工分支（ep.user_id）与亲友分支（re.user_id）UNION；display_time ASC；status 按时间窗改写六态。
 */
@Schema(name = "EmployeeActivityListRow")
public class EmployeeActivityListRowDoc {

	@Schema(description = "活动 id", example = "5")
	public Long id;

	@Schema(description = "企业（租户）id", example = "11")
	public Long company_id;

	@Schema(description = "活动图", nullable = true)
	public String pic;

	@Schema(description = "列表图", nullable = true)
	public String list_pic;

	@Schema(description = "活动名", example = "员工内购节")
	public String name;

	@Schema(description = "标题", example = "内购专场")
	public String title;

	@Schema(description = "页面模板 id", nullable = true)
	public Long pages_template_id;

	@Schema(description = "展示时间（秒）", example = "1767225600")
	public Integer display_time;

	@Schema(description = "员工购开始（秒）", example = "1767225600")
	public Integer employee_begin_time;

	@Schema(description = "员工购结束（秒）", example = "1767830400")
	public Integer employee_end_time;

	@Schema(description = "员工额度（分）", example = "100000")
	public Integer employee_limitfee;

	@Schema(description = "亲友可参与", nullable = true)
	public Boolean if_relative_join;

	@Schema(description = "邀请上限", example = "3")
	public Integer invite_limit;

	@Schema(description = "亲友开始（秒；响应 Long/null 归一）", nullable = true)
	public Long relative_begin_time;

	@Schema(description = "亲友结束（秒；同上）", nullable = true)
	public Long relative_end_time;

	@Schema(description = "共享额度", nullable = true)
	public Boolean if_share_limitfee;

	@Schema(description = "亲友额度（分）", example = "50000")
	public Integer relative_limitfee;

	@Schema(description = "起购金额（分）", nullable = true)
	public Integer minimum_amount;

	@Schema(description = "展示态（改写后 not_started/warm_up/ongoing/pending/cancel/over）", example = "ongoing")
	public String status;

	@Schema(description = "共享店铺", nullable = true)
	public Boolean if_share_store;

	@Schema(description = "创建时间（秒）", example = "1767225600")
	public Integer created;

	@Schema(description = "更新时间（秒）", example = "1767225600")
	public Integer updated;

	@Schema(description = "价格展示配置（JSON 解码对象；空白/非法 → null）", nullable = true)
	public Object price_display_config;

	@Schema(description = "折扣描述开关（**归一字符串 true/false**）", example = "false")
	public String is_discount_description_enabled;

	@Schema(description = "折扣描述", nullable = true)
	public String discount_description;

	@Schema(description = "口令开关（归一 0/1）", example = "0")
	public Integer is_passphrase_enabled;

	@Schema(description = "购买模式（cash/prepaid_point；旧活动 null）", example = "cash")
	public String purchase_mode;

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "当前会员 id", example = "101")
	public Long user_id;

	@Schema(description = "员工分支 1/亲友分支 0", example = "1")
	public Integer is_employee;

	@Schema(description = "亲友分支 1/员工分支 0", example = "0")
	public Integer is_relative;

	@Schema(description = "关联企业名", example = "示例企业")
	public String rel_enterprise;

	@Schema(description = "企业认证方式（null → 空串）", example = "mobile")
	public String auth_type;

	@Schema(description = "展示态文案（未开始/预热中/进行中/已暂停/已取消/已结束；随 status 改写）", example = "进行中")
	public String status_desc;

	@Schema(description = "当前用户口令已验证（0/1，Redis）", example = "0")
	public Integer passphrase_user_verified;

	@Schema(description = "额度三元组（**仅 need_aggregate 非空时出现**：limit_fee/aggregate_fee/left_fee）")
	public Object fee;
}
