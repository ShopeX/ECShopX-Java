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
 * 仅 OpenAPI 文档；秒杀资格成功信封（标准 ApiResult，promotions front
 * SeckillActivityController.getSeckillItemTicket → WxappSeckillItemTicketService
 * → WxappSeckillStoreTicketService.getTicket）。
 *
 * <p>证据：data 恒 **1 键 ticket**，两种取值：
 * <ul>
 *   <li>**Hashids 字符串**（普通秒杀）：编码 [num, seckillId, itemId, ts]，用于后续下单/取消</li>
 *   <li>**布尔 true**（{@code seckill_type=limited_time_sale} 限时特惠，不占库存票据）</li>
 * </ul>
 * 取不到票据（空串/false）→ 服务抛 422「已售罄」，不会返回空 ticket。
 *
 * <p>**副作用（GET 但有写）**：普通秒杀会写 Redis 票据哈希、扣减库存哈希，
 * 并**派发延迟取消票据 Job**；已有旧票据时先回补旧数量。
 */
@Schema(name = "PromotionsFrontSeckillItemTicketSuccessEnvelope")
public class PromotionsFrontSeckillItemTicketSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsFrontSeckillItemTicketDataDoc data;

	@Schema(name = "PromotionsFrontSeckillItemTicketData")
	public static class PromotionsFrontSeckillItemTicketDataDoc {

		@Schema(
				description =
						"资格票据：**普通秒杀为 Hashids 字符串**（编码 num/seckillId/itemId/ts）；"
								+ "**seckill_type=limited_time_sale 时为布尔 true**。取不到票据会返回 422「已售罄」而非空值",
				oneOf = {String.class, Boolean.class},
				example = "Ab3xY9kZ")
		public Object ticket;
	}
}