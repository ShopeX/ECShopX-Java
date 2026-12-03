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
 * 仅 OpenAPI 文档；保存会员签到日常积分配置成功信封（标准 ApiResult，MemberSignInDailyPointsService.saveDailyPoints）。
 * data 恒 8 键（同读取端点，复用 PromotionsMemberSigninDailyPointsData）。
 * 副作用（@Transactional）：按 company_id UPSERT member_signin_daily_points（查无 INSERT / 查有 UPDATE，updated=now）；
 * 无异步任务。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.daily_points.save")。
 */
@Schema(name = "PromotionsMemberSigninDailyPointsSaveSuccessEnvelope")
public class PromotionsMemberSigninDailyPointsSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后的配置（恒 8 键，回读实体）")
	public PromotionsMemberSigninDailyPointsSuccessEnvelopeDoc.PromotionsMemberSigninDailyPointsDataDoc data;
}