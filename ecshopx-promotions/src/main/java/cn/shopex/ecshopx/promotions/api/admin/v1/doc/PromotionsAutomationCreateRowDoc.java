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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建自动化营销响应行（PromotionActivityCreateService.toActivityListRow:469-522，恒 15 键）。
 * begin_time/end_time 为 **yyyy-MM-dd 字符串**、created/updated 为 **yyyy-MM-dd HH:mm:ss 字符串**（系统时区；null 保持 null）。
 * trigger_condition/discount_config：DB JSON 解析（空对象/数组 → []；非法 → null）；sms_params 解析 Map 或 null。
 * status 运行时推导：valid+begin>now → ready；valid+已开始 → processing；非 valid → invalid。
 * is_forever = end_time==5000000000。
 */
@Schema(name = "PromotionsAutomationCreateRow")
public class PromotionsAutomationCreateRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动类型（5 枚举）", example = "member_birthday")
	public String activity_type;

	@Schema(description = "活动名称", example = "生日关怀")
	public String title;

	@Schema(description = "触发条件（JSON 解析；空对象/数组 → []；非法 null）", example = "{\"trigger_time\":\"birthday_day\"}")
	public Object trigger_condition;

	@Schema(description = "优惠设置（JSON 解析同上）", example = "{\"coupons\":{\"1\":{\"coupon_id\":10}}}")
	public Object discount_config;

	@Schema(description = "短信参数（解析 Map；空/非法 null）", example = "null")
	public Object sms_params;

	@Schema(description = "短信开关（字符串 true/false）", example = "false")
	public String sms_isopen;

	@Schema(description = "活动状态（创建恒 valid；失效后 invalid）", example = "valid")
	public String activity_status;

	@Schema(description = "开始日期（**yyyy-MM-dd 字符串**，系统时区；null 保持）", example = "2026-12-04")
	public String begin_time;

	@Schema(description = "结束日期（yyyy-MM-dd 字符串）", example = "2027-12-04")
	public String end_time;

	@Schema(description = "创建时间（**yyyy-MM-dd HH:mm:ss 字符串**；null 保持）", example = "2026-12-04 08:00:00")
	public String created;

	@Schema(description = "更新时间（同格式字符串）", example = "2026-12-04 08:00:00")
	public String updated;

	@Schema(description = "运行时状态（ready 未开始 / processing 进行中 / invalid 已失效）", example = "processing")
	public String status;

	@Schema(description = "是否永久（end_time==5000000000）", example = "false")
	public Boolean is_forever;

}
