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
 * 仅 OpenAPI 文档；创建员工内购活动请求体（{@code @FlexibleBody Map}，ActivityController:542-555 →
 * ActivityCreateService.create:112-287）。11 字段恒必填（name/title/pic/share_pic/list_pic/pages_template_id/display_time/
 * employee_begin_time/employee_end_time/minimum_amount/close_modify_hours_after_activity）；
 * employee_limitfee 旧契约必填、新契约（purchase_mode）默认 0；if_relative_join=1 时 invite_limit/relative_begin_time/relative_end_time 必填；
 * if_share_limitfee=0 时 relative_limitfee 必填。purchase_mode 触发新契约（enterprise_configs/is_passphrase_enabled）。
 * 预热时间晚于购买开始时间 → 422。company_id/distributor_id/operator_id 由 JWT 注入。
 */
@Schema(name = "ActivityCreateBody")
public class ActivityCreateBodyDoc {

	@Schema(description = "活动名称（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例内购")
	public String name;

	@Schema(description = "活动标题（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例标题")
	public String title;

	@Schema(description = "活动图片（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/pic.jpg")
	public String pic;

	@Schema(description = "活动分享图片（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/share.jpg")
	public String share_pic;

	@Schema(description = "活动列表海报（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/list.jpg")
	public String list_pic;

	@Schema(description = "活动首页关联模板 ID（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Long pages_template_id;

	@Schema(description = "活动预热时间（必填，Unix 秒；不能晚于员工开始购买时间）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1700000000")
	public Integer display_time;

	@Schema(description = "员工购买开始时间（必填，Unix 秒）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1700000000")
	public Integer employee_begin_time;

	@Schema(description = "员工购买结束时间（必填，Unix 秒）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1800000000")
	public Integer employee_end_time;

	@Schema(description = "订单最低金额（必填，分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
	public Integer minimum_amount;

	@Schema(description = "活动结束后多少小时内可修改收货地址（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
	public Integer close_modify_hours_after_activity;

	@Schema(description = "员工可使用额度（分；旧契约必填，新契约默认 0）", nullable = true, example = "10000")
	public Integer employee_limitfee;

	@ArraySchema(schema = @Schema(type = "integer", format = "int64"),
			arraySchema = @Schema(description = "企业 ID 列表（可选）"))
	public List<Long> enterprise_id;

	@Schema(description = "亲友是否参与（可选，0/1）", nullable = true, example = "0")
	public Object if_relative_join;

	@Schema(description = "亲友是否共享员工额度（可选，0/1）", nullable = true, example = "0")
	public Object if_share_limitfee;

	@Schema(description = "员工可邀请亲友人数上限（if_relative_join=1 时必填）", nullable = true, example = "0")
	public Integer invite_limit;

	@Schema(description = "亲友购买开始时间（if_relative_join=1 时必填，Unix 秒）", nullable = true, example = "1700000000")
	public Integer relative_begin_time;

	@Schema(description = "亲友购买结束时间（if_relative_join=1 时必填，Unix 秒）", nullable = true, example = "1800000000")
	public Integer relative_end_time;

	@Schema(description = "亲友可使用额度（分；if_share_limitfee=0 时必填）", nullable = true, example = "0")
	public Integer relative_limitfee;

	@Schema(description = "优惠说明开关（可选，0/1）", nullable = true, example = "0")
	public Object is_discount_description_enabled;

	@Schema(description = "优惠说明（可选，缺省 \"\"）", nullable = true, example = "")
	public String discount_description;

	@Schema(description = "价格展示配置（可选，JSON）", nullable = true)
	public Object price_display_config;

	@Schema(description = "购买模式（可选；非空触发新契约）", nullable = true, example = "quota")
	public String purchase_mode;

	@Schema(description = "企业配置列表（新契约；按 enterprise_id 校验）", nullable = true)
	public Object enterprise_configs;

	@Schema(description = "口令开关（可选，新契约）", nullable = true, example = "false")
	public Object is_passphrase_enabled;
}