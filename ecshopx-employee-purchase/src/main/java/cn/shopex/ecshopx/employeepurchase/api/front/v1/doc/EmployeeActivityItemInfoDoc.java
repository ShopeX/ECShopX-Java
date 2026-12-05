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
 * 仅 OpenAPI 文档；内购活动商品详情 activity_info（buildActivityInfoMap，31 固定键）。
 * 来源 employee_purchase_activities 域字段直出：null 兜底仅 distributor_id/operator_id/invite_limit/relative_limitfee/minimum_amount/close_modify_hours_after_activity → 0；
 * 布尔归一 0/1（if_relative_join/if_share_limitfee/if_share_store/is_discount_description_enabled）；enterprise_id CSV → Long 数组；status 为 DB 原始值（不做时间窗六态改写）。
 */
@Schema(name = "EmployeeActivityItemInfo", description = "活动信息（31 固定键，buildActivityInfoMap）")
public class EmployeeActivityItemInfoDoc {

	@Schema(description = "活动 id", example = "5")
	public Long id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id（null → 0；0 表示商城企业）", example = "0")
	public Integer distributor_id;

	@Schema(description = "操作 id（null → 0）", example = "0")
	public Integer operator_id;

	@Schema(description = "活动名", example = "员工内购节")
	public String name;

	@Schema(description = "活动标题", example = "内购专场")
	public String title;

	@Schema(description = "活动首页模版 id（DB 原样，可 null）", example = "0", nullable = true)
	public Long pages_template_id;

	@Schema(description = "活动图片（DB 原样，可 null）", nullable = true)
	public String pic;

	@Schema(description = "活动分享图片（DB 原样，可 null）", nullable = true)
	public String share_pic;

	@Schema(description = "参与企业 id 数组（CSV 解析；非法段忽略）", example = "[2]")
	public java.util.List<Long> enterprise_id;

	@Schema(description = "活动展示(预热)时间（秒，可 null）", example = "1767225600", nullable = true)
	public Integer display_time;

	@Schema(description = "员工开始购买时间（秒，可 null）", example = "1767225600", nullable = true)
	public Integer employee_begin_time;

	@Schema(description = "员工结束购买时间（秒，可 null）", example = "1767830400", nullable = true)
	public Integer employee_end_time;

	@Schema(description = "员工额度（分，可 null）", example = "100000", nullable = true)
	public Integer employee_limitfee;

	@Schema(description = "亲友可参与（0/1；prepaid_point 恒 0）", example = "1")
	public Integer if_relative_join;

	@Schema(description = "员工邀请亲友上限（null → 0）", example = "3")
	public Integer invite_limit;

	@Schema(description = "亲友开始购买时间（秒，可 null）", nullable = true)
	public Integer relative_begin_time;

	@Schema(description = "亲友结束购买时间（秒，可 null）", nullable = true)
	public Integer relative_end_time;

	@Schema(description = "亲友共享员工额度（0/1）", example = "0")
	public Integer if_share_limitfee;

	@Schema(description = "家属额度（分；null → 0）", example = "0")
	public Integer relative_limitfee;

	@Schema(description = "起定金额（分；null → 0）", example = "0")
	public Integer minimum_amount;

	@Schema(description = "购买方式（cash/prepaid_point；旧活动可 null）", example = "cash", nullable = true)
	public String purchase_mode;

	@Schema(description = "模式文案（现金/预充点数/空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "活动后数小时关闭修改（null → 0）", example = "0")
	public Integer close_modify_hours_after_activity;

	@Schema(description = "DB 原始状态（active/cancel/pending/over；**不做时间窗改写**）", example = "active")
	public String status;

	@Schema(description = "共享库存（0/1）", example = "0")
	public Integer if_share_store;

	@Schema(description = "价格展示配置（DB JSON 串原样，可 null）", nullable = true)
	public String price_display_config;

	@Schema(description = "优惠说明开关（0/1）", example = "0")
	public Integer is_discount_description_enabled;

	@Schema(description = "优惠说明", example = "优惠详情见活动页")
	public String discount_description;

	@Schema(description = "创建时间（秒，可 null）", example = "1767139200", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（秒，可 null）", nullable = true)
	public Integer updated;
}
