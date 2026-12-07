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
 * 仅 OpenAPI 文档；秒杀资格**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（i18n，默认 zh_CN；按校验顺序）：
 * <ul>
 *   <li>活动或商品不存在 —— 活动行或关联商品行查无</li>
 *   <li>您不在该活动适用人群内 —— 人群标签不匹配（服务内硬编码）</li>
 *   <li>购买数量超过限购 —— num &gt; limit_num（limit_num&gt;0 时）</li>
 *   <li>活动已关闭 / 活动未开始 / 活动已结束 —— 关联商品生命周期 status 为 close / waiting|in_the_notice / it_has_ended</li>
 *   <li>每人限购{N}件 —— 累计已购 + num 超过 limit_num（动态数字）</li>
 *   <li>库存不足 —— 扣减后库存为负（同时回滚票据与库存）</li>
 *   <li>已售罄 —— 票据取值为空串/false</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontSeckillItemTicketBizFailEnvelope",
		description = "秒杀资格业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontSeckillItemTicketBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSeckillItemTicketBizFailDataDoc data;

	@Schema(name = "PromotionsFrontSeckillItemTicketBizFailData")
	public static class PromotionsFrontSeckillItemTicketBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "已售罄")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}