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
import java.util.List;

/**
 * 仅 OpenAPI 文档；新增会员签到活动请求体（POST /member-signin/activities，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 MemberSignInActivityService.createActivity + MemberSigninActivitySaveRules。
 * 时间仅接受 **Unix 秒整数或纯数字字符串**（无日期字符串/毫秒换算）；periodDays=系统时区自然日差+1。
 * 校验失败 BadRequestException → 类级 DINGO_422 嵌入 422（HTTP 200，文案本地化）。
 */
@Schema(name = "PromotionsMemberSigninActivityCreateBody")
public class PromotionsMemberSigninActivityCreateBodyDoc {

	@Schema(description = "活动名称（**必填**，trim 后 1-50 字符；否则 422「活动名称不合法」）",
			example = "双12累计签到", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "开始时间（**必填 Unix 秒**，整数或纯数字字符串；缺失/非法 → 422「活动时间不合法」；"
			+ "**begin<now 或 begin>end 亦 422 同文案**；与本公司既有活动时间重叠（含边界相等）→ 422「活动时间与已有活动冲突」）",
			example = "1765296000", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object begin_time;

	@Schema(description = "结束时间（**必填 Unix 秒**，格式同 begin_time；缺失/非法 → 422「活动时间不合法」）",
			example = "1765555200", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "阶梯奖励数组（**必填非空**否则 422「请至少配置一个阶梯奖励」；元素须对象否则 422「阶梯配置不合法」；"
			+ "tier_count 重复 → 422「阶梯累计次数不可重复」；保存按 tier_count 升序重排 sort_order）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<PromotionsMemberSigninTierBodyDoc> tiers;

	@Schema(name = "PromotionsMemberSigninTierBody", description = "阶梯奖励行")
	public static class PromotionsMemberSigninTierBodyDoc {

		@Schema(description = "累计签到次数（**必填 1..periodDays 整数**（periodDays=起止系统时区自然日差+1）；否则 422「阶梯配置不合法」；不可重复）",
				example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
		public Integer tier_count;

		@Schema(description = "积分奖励（可选；null/空白 → 视为未配置；非负整数 ≤Integer.MAX；**0 视为未配置**；与 coupon_id 至少一项有效否则 422「每个阶梯至少配置积分或优惠券」）",
				example = "10")
		public Object points_reward;

		@Schema(description = "优惠券模板 card_id（可选；≤0/非法 → 视为未配置；>0 时校验：本公司查有 + kq_status=0 正常 + 未过期（end_date>now 或 0/null）"
				+ "+ 库存 quantity>已发放数，否则 422「阶梯优惠券无效或库存不足」）",
				example = "10")
		public Object coupon_id;
	}
}