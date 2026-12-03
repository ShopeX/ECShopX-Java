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
 * 仅 OpenAPI 文档；保存会员签到日常积分配置请求体（PUT /member-signin/daily-points，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 MemberSigninDailyPointsRules：7 天积分键**全可选**（null/空白 → 0；数字须整数值 ≥0 ≤Integer.MAX；
 * 字符串禁小数点/科学计数法）；rule_desc 可选（null → ""；**非字符串或 ＞65535 字符 → 422「签到规则说明无效」**）。
 * 非法积分 → 422「日常积分配置无效，请填写非负整数」（本地化）。
 */
@Schema(name = "PromotionsMemberSigninDailyPointsSaveBody")
public class PromotionsMemberSigninDailyPointsSaveBodyDoc {

	@Schema(description = "周一签到积分（可选；null/空白 → 0；整数值 0..Integer.MAX；小数/负数/含 . e E 字符串 → 422「日常积分配置无效，请填写非负整数」）", example = "1")
	public Object points_mon;

	@Schema(description = "周二签到积分（校验同 points_mon）", example = "1")
	public Object points_tue;

	@Schema(description = "周三签到积分（校验同 points_mon）", example = "1")
	public Object points_wed;

	@Schema(description = "周四签到积分（校验同 points_mon）", example = "1")
	public Object points_thu;

	@Schema(description = "周五签到积分（校验同 points_mon）", example = "1")
	public Object points_fri;

	@Schema(description = "周六签到积分（校验同 points_mon）", example = "2")
	public Object points_sat;

	@Schema(description = "周日签到积分（校验同 points_mon）", example = "2")
	public Object points_sun;

	@Schema(description = "签到规则说明（可选；null → \"\"；**须字符串且 ≤65535 字符**，否则 422「签到规则说明无效」）", example = "每日签到得积分，连续签到有惊喜")
	public String rule_desc;
}