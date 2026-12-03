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
 * 仅 OpenAPI 文档；中止会员签到活动成功信封（标准 ApiResult，MemberSignInActivityService.stopActivity）。
 * data 恒 3 键 id/end_time（=now）/display_status（恒 ended）。
 * 副作用（@Transactional）：UPDATE member_signin_activity SET end_time=now、updated=now WHERE id+company（0 行 → 422「活动不存在」）；
 * **不改 config_version、不动阶梯行**；无异步任务。POST 触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.activities.stop")。
 */
@Schema(name = "PromotionsMemberSigninActivityStopSuccessEnvelope")
public class PromotionsMemberSigninActivityStopSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "中止结果（恒 3 键）")
	public PromotionsMemberSigninActivityStopDataDoc data;

	@Schema(name = "PromotionsMemberSigninActivityStopData")
	public static class PromotionsMemberSigninActivityStopDataDoc {

		@Schema(description = "活动 ID（path 回显）", example = "1")
		public Long id;

		@Schema(description = "新结束时间（Unix 秒，=now）", example = "1764892800")
		public Long end_time;

		@Schema(description = "展示态，恒 ended", example = "ended")
		public String display_status;
	}
}