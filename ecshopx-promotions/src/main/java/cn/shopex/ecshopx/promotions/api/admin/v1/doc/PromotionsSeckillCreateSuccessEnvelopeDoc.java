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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建秒杀成功信封（标准 ApiResult，SeckillActivityController.createSeckillActivity）。
 * data 恒 26 键（buildResponseMap，见 PromotionsSeckillCreateRow；items 行 21 键）。
 * 副作用（@Transactional）：INSERT seckill_activity + 多语言 UPSERT + 逐命中 SKU INSERT seckill_rel_goods +
 * **normal 类型 hset Redis 库存（TTL=end+1 天）** + ASYNC Redis slow 队列 job:143 SavePromotionItemTag；
 * AFTER_COMMIT：job:138 SalespersonItemsShelvesJob（seckill/limited_time_sale）+ SeckillActivityCommittedEvent。POST 触发 @ShopLog。
 * @Activated(routeAlias="Promotions.seckill.add"（首字母大写 P 原样）)。
 */
@Schema(name = "PromotionsSeckillCreateSuccessEnvelope")
public class PromotionsSeckillCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建活动行（恒 26 键）")
	public PromotionsSeckillCreateRowDoc data;
}