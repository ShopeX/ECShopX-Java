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
 * 仅 OpenAPI 文档；H5 兑换券锁定商品成功信封（标准 ApiResult，front UserDiscountController.exchangeCard）。
 * 证据：{@code UserDiscountExchangeCardTransactionService.exchangeCard}（@Transactional）成功恒 true
 * （含**幂等分支**：券已锁定同一 item_id+distributor_id → 直接 true 不再扣库存）；
 * 控制器返回 data={status:true}。失败一律 ResourceException 嵌入 422（见 KaquanFrontExchangeCardBizFailEnvelope），无软失败形态。
 */
@Schema(name = "KaquanFrontExchangeCardSuccessEnvelope")
public class KaquanFrontExchangeCardSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "锁定结果")
	public KaquanFrontExchangeCardDataDoc data;

	@Schema(name = "KaquanFrontExchangeCardData")
	public static class KaquanFrontExchangeCardDataDoc {

		@Schema(description = "恒 true（成功或幂等重复锁定；失败走嵌入 422）", example = "true")
		public Boolean status;
	}
}