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
 * 仅 OpenAPI 文档；取消秒杀资格成功信封（标准 ApiResult，promotions front
 * SeckillActivityController.cancelSeckillTicket）。
 *
 * <p>证据：控制器恒 {@code {status: true}} —— data 恒 1 键 **status=true（布尔）**，
 * **与是否真的取消无关**：票据解码不足 3 段、Redis 中票据与入参不一致等情况服务都直接返回 true 且不改动。
 *
 * <p>**副作用（条件写 Redis）**：票据匹配时删除
 * {@code seckillTicketCompany{companyId}:actid{seckillId}:itemid{itemId}} 哈希中的用户字段，
 * 并把 {@code seckillActivityItemStore:{companyId}:{seckillId}} 的 {@code store_{itemId}} **回补 buyNum**
 * （回补后为负则置 "0"）。无写库。
 */
@Schema(name = "PromotionsFrontSeckillCancelTicketSuccessEnvelope")
public class PromotionsFrontSeckillCancelTicketSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsFrontSeckillCancelTicketDataDoc data;

	@Schema(name = "PromotionsFrontSeckillCancelTicketData")
	public static class PromotionsFrontSeckillCancelTicketDataDoc {

		@Schema(description = "恒布尔 true（**票据无效或不匹配时同样返回 true，且不做任何改动**）", example = "true")
		public Boolean status;
	}
}