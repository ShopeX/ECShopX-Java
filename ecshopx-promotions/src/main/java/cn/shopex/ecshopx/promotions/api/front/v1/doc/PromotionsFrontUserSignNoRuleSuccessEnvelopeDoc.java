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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户签到**未命中奖励规则**的成功信封（标准 ApiResult，promotions front
 * UserSignController.signIn → UserSignFrontSignInService.signIn 返回 false）。
 *
 * <p>证据：{@code matchedRule=false}（连续签到天数没有对应的 user_sign_in_rules 行）→
 * {@code ApiResult.ok(new LinkedHashMap<>())} → **data 为空对象 {}**（**不是 null、不是数组**）。
 * 签到记录本身已写入。
 *
 * <p>命中规则时走另一形态：**data 键被 NON_NULL 省略**，见
 * {@code PromotionsFrontUserSignRewardedSuccessEnvelope}。
 */
@Schema(
		name = "PromotionsFrontUserSignNoRuleSuccessEnvelope",
		description = "用户签到成功（未命中奖励规则）：data 为空对象 {}")
public class PromotionsFrontUserSignNoRuleSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**空对象 {}**（未命中连续签到奖励规则；签到记录已写入）", example = "{}")
	public PromotionsFrontUserSignEmptyDataDoc data;

	@Schema(name = "PromotionsFrontUserSignEmptyData", description = "空对象（无任何键）")
	public static class PromotionsFrontUserSignEmptyDataDoc {
	}
}