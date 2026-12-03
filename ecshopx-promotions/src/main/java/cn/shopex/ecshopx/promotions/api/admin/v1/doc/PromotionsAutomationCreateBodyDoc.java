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
 * 仅 OpenAPI 文档；创建自动化营销请求体（ActivityPromotionsController.createActivity，@FlexibleBody Map required=true，
 * 空 body → 422「请求体不能为空」）。**query 首个非空白值先取，body 同名键覆盖**；company_id 由 JWT 强制覆盖。
 * 校验链（PromotionActivityCreateService.createActivity，文案本地化）：title 必填 ≤20 码点 →
 * is_forever=true（忽略大小写）→ begin=now/end=5000000000；否则 begin_time/end_time 必填
 * （Number/纯数字串毫秒≥1e12 自动除 1000，或 yyyy-MM-dd → 系统时区当日 0 点；Boolean/Map/数组 → 格式错误；end≤now → 请选择有效的时间）→
 * sms_isopen 归一（缺失→false 串；Boolean/Number→true/false 串；String 原样）→ activity_type 5 枚举 →
 * 同类型 valid 活动数 ≥1 → 「当前营销活动不可再添加」→ discount_config 须对象且 coupons/goods 至少一档（Map/Collection 计数；其他形状 → 档位格式不正确；各 ≤10）→
 * trigger_condition 须对象 + 按类型校验（birthday/anniversary：trigger_time 三枚举；member_day：trigger_time 对象 type=every_year/month/day/week + month/day/week 非零值；upgrade 二类无校验）。
 */
@Schema(name = "PromotionsAutomationCreateBody")
public class PromotionsAutomationCreateBodyDoc {

	@Schema(description = "活动名称（**必填非空白 ≤20 码点**，否则 422「活动名称不能超过20个字」；trim 存储；多语言 title upsert）", example = "生日关怀")
	public String title;

	@Schema(description = "活动类型（**必填 5 枚举**：member_birthday/member_anniversary/member_day/member_upgrade/member_vip_upgrade；否则 422「请选择正确的营销活动」）", example = "member_birthday")
	public String activity_type;

	@Schema(description = "是否永久（字符串 true 忽略大小写 → begin=now、end=5000000000，忽略传入时间；其余走时间校验）", example = "false")
	public Object is_forever;

	@Schema(description = "开始时间（非永久必填；Unix 秒/毫秒（≥1e12 除 1000）或 yyyy-MM-dd；缺失「请填写活动时间」，Boolean/Map/数组/非法「活动时间格式不正确」）", example = "2026-12-04")
	public Object begin_time;

	@Schema(description = "结束时间（非永久必填；解析同 begin_time；**≤now → 422「请选择有效的时间」**）", example = "2027-12-04")
	public Object end_time;

	@Schema(description = "优惠设置（**必填对象**；coupons/goods 至少一档非空，否则 422「请进行优惠设置」；档位为 Map/Collection（其他形状 → 「优惠券/商品档位格式不正确」）；coupons ≤10「最多选择10张优惠券」、goods ≤10「最多选择10件商品」；键值透传 JSON 存储）", example = "{\"coupons\":{\"1\":{\"coupon_id\":10}}}")
	public Object discount_config;

	@Schema(description = "触发条件（**必填对象**，否则 422「触发条件须为 JSON 对象」；birthday：trigger_time=birthday_month/week/day；anniversary：anniversary_month/week/day（否则「请选择赠送方式」）；member_day：trigger_time={type:every_year(month+day)/every_month(day)/every_week(week)}，值非空白非0（否则「请选择具体赠送的日期」）；upgrade 二类不校验内容）", example = "{\"trigger_time\":\"birthday_day\"}")
	public Object trigger_condition;

	@Schema(description = "短信开关（可选；缺失→false 串；Boolean/Number 归一 true/false 串；String 原样存储）", example = "false")
	public Object sms_isopen;

	@Schema(description = "短信参数（可选；Map → JSON 存储；非 Map → null）", example = "")
	public Object sms_params;

	@Schema(description = "国家码（非空白优先作为多语言 langTag，否则请求语言）", example = "CN")
	public String country_code;

}
