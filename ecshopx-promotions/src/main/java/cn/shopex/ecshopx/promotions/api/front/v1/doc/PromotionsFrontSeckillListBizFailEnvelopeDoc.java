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
 * 仅 OpenAPI 文档；秒杀列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>本端点**不做参数校验**：status/item_type/seckill_type 任意串只会影响查询条件（无匹配 → list=[]），
 * page/pageSize 非整数或 &lt;1 静默保留默认，均不报错。唯一可证的 422 分支是
 * {@code CompanyDefaultCurrencyService.getCur} 插入默认币种后仍查不到时抛出的
 * ResourceException「默认货币初始化失败」。
 */
@Schema(
		name = "PromotionsFrontSeckillListBizFailEnvelope",
		description = "秒杀列表业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontSeckillListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontSeckillListBizFailDataDoc data;

	@Schema(name = "PromotionsFrontSeckillListBizFailData")
	public static class PromotionsFrontSeckillListBizFailDataDoc {

		@Schema(description = "错误文案（默认币种初始化失败）", example = "默认货币初始化失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}