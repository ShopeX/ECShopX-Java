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
 * 仅 OpenAPI 文档；新增会员签到活动成功信封（标准 ApiResult，createActivity → getActivity 回读）。
 * data 恒 8 键（toActivitySummary 7 键 + **tiers** 数组，行 3 键按 tier_count ASC），见 PromotionsMemberSigninActivityCreateRow。
 * 副作用（@Transactional）：INSERT member_signin_activity（config_version=1、created/updated=now）+ 逐阶梯 INSERT tier（sort_order 按 tier_count 升序）；
 * 无异步任务。POST 触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.activities.create")。
 */
@Schema(name = "PromotionsMemberSigninActivityCreateSuccessEnvelope")
public class PromotionsMemberSigninActivityCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建活动行（恒 8 键，含 tiers）")
	public PromotionsMemberSigninActivityCreateRowDoc data;

	@Schema(name = "PromotionsMemberSigninActivityCreateRow")
	public static class PromotionsMemberSigninActivityCreateRowDoc {

		@Schema(description = "活动 ID", example = "1")
		public Long id;

		@Schema(description = "活动名称", example = "双12累计签到")
		public String name;

		@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
		public Long begin_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
		public Long end_time;

		@Schema(description = "展示态（计算）：not_started / in_progress（begin≤now≤end）/ ended（含 end<begin）", example = "not_started")
		public String display_status;

		@Schema(description = "配置乐观锁版本（新建 1）", example = "1")
		public Long config_version;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "阶梯奖励数组（tier_count ASC；行恒 3 键）")
		public List<PromotionsMemberSigninTierRowDoc> tiers;
	}
}