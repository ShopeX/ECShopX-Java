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
 * 仅 OpenAPI 文档；会员签到活动详情成功信封（标准 ApiResult，MemberSignInActivityService.getActivity）。
 * data 恒 8 键（toActivitySummary 7 键 + tiers 3 键行按 tier_count ASC），与创建返回同构（复用 PromotionsMemberSigninActivityCreateRow）。
 * 副作用：无（只读 + 阶梯 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.activities.get")。
 */
@Schema(name = "PromotionsMemberSigninActivityDetailSuccessEnvelope")
public class PromotionsMemberSigninActivityDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "活动详情行（恒 8 键，含 tiers）")
	public PromotionsMemberSigninActivityCreateSuccessEnvelopeDoc.PromotionsMemberSigninActivityCreateRowDoc data;
}