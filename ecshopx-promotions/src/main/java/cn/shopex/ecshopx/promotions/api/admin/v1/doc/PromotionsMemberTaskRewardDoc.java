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
 * 仅 OpenAPI 文档；会员任务奖励项（MemberTaskRewardsDisplayService.buildRewards，**两形态**）：
 * kind=points → 恒 2 键 {kind,points}；kind=coupon → {kind,coupon_id} + **条件 title**（本公司卡券查有且非空时）。
 */
@Schema(name = "PromotionsMemberTaskReward", description = "奖励项（points 2 键 / coupon 2-3 键）")
public class PromotionsMemberTaskRewardDoc {

	@Schema(description = "奖励种类：points 积分 / coupon 优惠券", example = "points", allowableValues = {"points", "coupon"})
	public String kind;

	@Schema(description = "【仅 kind=points】积分数（>0）", example = "10")
	public Long points;

	@Schema(description = "【仅 kind=coupon】卡券模板 card_id（>0）", example = "10")
	public Long coupon_id;

	@Schema(description = "【条件键：kind=coupon 且券查有】卡券名", example = "满100减10券")
	public String title;
}