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
 * 仅 OpenAPI 文档；会员签到日常积分配置成功信封（标准 ApiResult，MemberSignInDailyPointsService.getDailyPoints）。
 * data 恒 8 键（points_mon..points_sun + rule_desc；MemberSigninDailyPointsPayload.toMap）。
 * **未配置（selectById(companyId) 查无）→ 7 个 0 + rule_desc ""（仍成功 200）**；DB null 值归一 0/""。
 * 副作用：无（只读单行）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.daily_points.get")。
 */
@Schema(name = "PromotionsMemberSigninDailyPointsSuccessEnvelope")
public class PromotionsMemberSigninDailyPointsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "日常积分配置（恒 8 键；未配置全 0/空串）")
	public PromotionsMemberSigninDailyPointsDataDoc data;

	@Schema(name = "PromotionsMemberSigninDailyPointsData")
	public static class PromotionsMemberSigninDailyPointsDataDoc {

		@Schema(description = "周一签到积分（null → 0）", example = "1")
		public Integer points_mon;

		@Schema(description = "周二签到积分（null → 0）", example = "1")
		public Integer points_tue;

		@Schema(description = "周三签到积分（null → 0）", example = "1")
		public Integer points_wed;

		@Schema(description = "周四签到积分（null → 0）", example = "1")
		public Integer points_thu;

		@Schema(description = "周五签到积分（null → 0）", example = "1")
		public Integer points_fri;

		@Schema(description = "周六签到积分（null → 0）", example = "2")
		public Integer points_sat;

		@Schema(description = "周日签到积分（null → 0）", example = "2")
		public Integer points_sun;

		@Schema(description = "签到规则说明（null → \"\"）", example = "每日签到得积分，连续签到有惊喜")
		public String rule_desc;
	}
}