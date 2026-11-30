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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；员工内购活动详情行（EmployeePurchaseActivityInfoService.getActivityInfo:52-154）。多分支联合：
 * 公共键 + 新契约键（purchase_mode/purchase_mode_desc/enterprise_configs）或旧契约键（employee_limitfee/passphrase_enterprises）；
 * status 重写为展示态，status_desc 条件出现；is_discount_description_enabled/is_passphrase_enabled 字符串 true/false。类型证据：Activities 域。
 */
@Schema(name = "ActivityInfoRow", description = "员工内购活动详情行（多分支联合）")
public class ActivityInfoRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（0 表示商城）", example = "0")
	public Integer distributor_id;

	@Schema(description = "操作员 ID", example = "1")
	public Integer operator_id;

	@Schema(description = "活动名称", example = "示例内购")
	public String name;

	@Schema(description = "活动标题", example = "示例标题")
	public String title;

	@Schema(description = "活动首页模板 ID", example = "1")
	public Long pages_template_id;

	@Schema(description = "活动图片", example = "https://cdn.example.com/pic.jpg")
	public String pic;

	@Schema(description = "活动分享图片", example = "https://cdn.example.com/share.jpg")
	public String share_pic;

	@Schema(description = "列表海报", example = "https://cdn.example.com/list.jpg")
	public String list_pic;

	@ArraySchema(schema = @Schema(type = "integer", format = "int64"),
			arraySchema = @Schema(description = "企业 ID 数组（CSV 解析）"))
	public List<Long> enterprise_id;

	@Schema(description = "活动预热时间（Unix 秒）", example = "1700000000")
	public Integer display_time;

	@Schema(description = "员工购买开始时间（Unix 秒）", example = "1700000000")
	public Integer employee_begin_time;

	@Schema(description = "员工购买结束时间（Unix 秒）", example = "1800000000")
	public Integer employee_end_time;

	@Schema(description = "购买模式（仅新契约）", nullable = true, example = "quota")
	public String purchase_mode;

	@Schema(description = "购买模式描述（仅新契约）", nullable = true, example = "额度")
	public String purchase_mode_desc;

	@Schema(description = "员工额度（分；仅旧契约）", nullable = true, example = "10000")
	public Integer employee_limitfee;

	@Schema(description = "亲友是否参与", example = "false")
	public Boolean if_relative_join;

	@Schema(description = "员工邀请亲友上限", example = "0")
	public Integer invite_limit;

	@Schema(description = "亲友购买开始时间（Unix 秒，可空）", nullable = true)
	public Integer relative_begin_time;

	@Schema(description = "亲友购买结束时间（Unix 秒，可空）", nullable = true)
	public Integer relative_end_time;

	@Schema(description = "亲友是否共享员工额度（亲友参与时 Boolean，否则 0/1）", example = "0")
	public Object if_share_limitfee;

	@Schema(description = "家属额度（分）", example = "0")
	public Integer relative_limitfee;

	@Schema(description = "起订金额（分）", example = "0")
	public Integer minimum_amount;

	@Schema(description = "活动后数小时关闭修改", example = "0")
	public Integer close_modify_hours_after_activity;

	@Schema(description = "展示状态（重写：not_started/warm_up/ongoing/pending/cancel/over）", example = "ongoing")
	public String status;

	@Schema(description = "展示状态描述（条件出现）", nullable = true, example = "进行中")
	public String status_desc;

	@Schema(description = "是否共享库存", example = "false")
	public Boolean if_share_store;

	@Schema(description = "价格展示配置（JSON 解析，可空）", nullable = true)
	public Object price_display_config;

	@Schema(description = "优惠说明开关（字符串 true/false）", example = "false")
	public String is_discount_description_enabled;

	@Schema(description = "优惠说明（缺省 \"\"）", example = "")
	public String discount_description;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "口令开关（字符串 true/false）", example = "false")
	public String is_passphrase_enabled;

	@Schema(description = "企业配置列表（仅新契约）", nullable = true)
	public Object enterprise_configs;

	@Schema(description = "口令企业列表（仅旧契约）", nullable = true)
	public Object passphrase_enterprises;
}