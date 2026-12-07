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
 * 仅 OpenAPI 文档；秒杀资格**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案（i18n，默认 zh_CN）：
 * <ul>
 *   <li>秒杀活动 ID 必填 —— seckill_id 缺失/空白/非 long/&lt;1</li>
 *   <li>商品id参数缺失 —— item_id 同上</li>
 *   <li>购买数量参数无效 —— num 非整数或 &lt;1（空白按 1 处理）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontSeckillItemTicketParamFailEnvelope",
		description = "秒杀资格参数失败信封（HTTP 200，data.status_code=400）")
public class PromotionsFrontSeckillItemTicketParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSeckillItemTicketParamFailDataDoc data;

	@Schema(name = "PromotionsFrontSeckillItemTicketParamFailData")
	public static class PromotionsFrontSeckillItemTicketParamFailDataDoc {

		@Schema(
				description = "错误文案（秒杀活动 ID 必填 / 商品id参数缺失 / 购买数量参数无效）",
				example = "秒杀活动 ID 必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}