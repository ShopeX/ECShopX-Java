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
 * 仅 OpenAPI 文档；会员签到活动阶梯行（MemberSigninActivitySaveRules.toTierMaps，恒 3 键）。
 * 类型证据 MemberSigninActivityTier 域。按 tier_count ASC 排序返回；未配置侧恒 null。
 */
@Schema(name = "PromotionsMemberSigninTierRow")
public class PromotionsMemberSigninTierRowDoc {

	@Schema(description = "累计签到次数（1..periodDays，唯一）", example = "3")
	public Integer tier_count;

	@Schema(description = "积分奖励（未配置 null；配置时 >0）", example = "10")
	public Integer points_reward;

	@Schema(description = "优惠券模板 card_id（未配置 null；配置时 >0）", example = "10")
	public Long coupon_id;
}