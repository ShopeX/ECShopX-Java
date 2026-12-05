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
 * 仅 OpenAPI 文档；H5 兑换券锁定商品业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController.exchangeCard → UserDiscountExchangeCardTransactionService）固定文案：
 * 参数错误（三键缺失/非法）；兑换券不存在；兑换券使用失败，该兑换券已被使用或无效（status 非 1/10）；兑换券类型错误（card_type≠new_gift）；
 * 兑换券使用失败，该兑换券未到使用日期 / 已过期；兑换券使用失败，店铺不存在；兑换券模板不存在；兑换券使用失败，不适用的门店 / 不适用的商品；
 * 兑换券使用失败，该商品兑换已达到上限；兑换券使用失败，请稍后重试..（Redis 锁 3 次未获取）；兑换券使用失败，该商品库存已用尽。
 */
@Schema(
		name = "KaquanFrontExchangeCardBizFailEnvelope",
		description = "兑换券锁定业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontExchangeCardBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontExchangeCardBizFailDataDoc data;

	@Schema(name = "KaquanFrontExchangeCardBizFailData")
	public static class KaquanFrontExchangeCardBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "兑换券使用失败，该商品库存已用尽")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}