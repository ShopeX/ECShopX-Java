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
 * 仅 OpenAPI 文档；H5 自助核销业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController.userUsedCard → UserDiscountConsumCardService.userUsedCardSelfConsume）固定文案：
 * code/shop_id 空白或字面 0 → 「核销卡券失败,提交卡券信息有误.」；claims 缺失/user_id 非正 → 「使用失败，信息有误」；
 * company 缺陷 → 「删除卡券失败，信息有误」；查无券/status null 或非 1/4 → 「优惠券使用失败，该优惠券已被使用或无效」；
 * begin_date>now → 「优惠券使用失败，该优惠券未到使用日期」；end_date≤now → 「优惠券使用失败，该优惠券已过期」；
 * card_id≤0 或模板查无 → 「该优惠券已失效」；use_scenes=SELF 且传 verify_code 与模板 self_consume_code 不符 → 「优惠券使用失败，您的验证码错误」。
 */
@Schema(
		name = "KaquanFrontUsedCardBizFailEnvelope",
		description = "自助核销业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontUsedCardBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontUsedCardBizFailDataDoc data;

	@Schema(name = "KaquanFrontUsedCardBizFailData")
	public static class KaquanFrontUsedCardBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "优惠券使用失败，您的验证码错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}