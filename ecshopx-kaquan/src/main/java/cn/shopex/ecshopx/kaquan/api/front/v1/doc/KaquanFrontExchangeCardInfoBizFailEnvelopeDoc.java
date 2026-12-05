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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 兑换券码信息业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController.exchangeCardInfo → UserDiscountExchangeCardInfoService）固定文案：
 * user_card_id 空白/字面 0 → 「user_card_id 必填」；非 Long → 「兑换券不存在」；
 * 券记录查无 → 「兑换券不存在」；card_type≠new_gift → 「兑换券类型错误」；status≠10 → 「兑换券状态错误」。
 */
@Schema(
		name = "KaquanFrontExchangeCardInfoBizFailEnvelope",
		description = "兑换券码信息业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontExchangeCardInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontExchangeCardInfoBizFailDataDoc data;

	@Schema(name = "KaquanFrontExchangeCardInfoBizFailData")
	public static class KaquanFrontExchangeCardInfoBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "兑换券状态错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}