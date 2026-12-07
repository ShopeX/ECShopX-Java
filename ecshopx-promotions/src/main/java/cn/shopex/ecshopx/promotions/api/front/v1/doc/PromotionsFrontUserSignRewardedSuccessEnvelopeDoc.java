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
 * 仅 OpenAPI 文档；用户签到**命中奖励规则**的成功信封（标准 ApiResult，promotions front
 * UserSignController.signIn → UserSignFrontSignInService.signIn 返回 true）。
 *
 * <p>证据：{@code matchedRule=true} → {@code ApiResult.ok(null)}，
 * 而 {@code ApiResult} 标注 {@code @JsonInclude(NON_NULL)} →
 * **响应只有 {code,msg} 两键，data 键整体不出现**（不是 {@code data:null}）。
 *
 * <p>**奖励内容不在响应里**：命中的规则名与 reward_text 只写入 user_sign_in_logs，
 * 实际发放（积分/优惠券/券包）为服务端副作用。
 */
@Schema(
		name = "PromotionsFrontUserSignRewardedSuccessEnvelope",
		description = "用户签到成功（命中奖励规则并已发奖）：**无 data 键**，只有 code/msg")
public class PromotionsFrontUserSignRewardedSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;
}