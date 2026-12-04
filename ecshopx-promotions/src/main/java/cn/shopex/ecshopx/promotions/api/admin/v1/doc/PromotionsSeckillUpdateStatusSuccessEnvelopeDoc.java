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
 * 仅 OpenAPI 文档；秒杀状态（结束活动）成功信封（标准 ApiResult，SeckillActivityController.updateStatus）。
 * data 恒 1 键 status（Boolean true）。**语义为单向结束（disabled=true），非启停切换**。
 * 副作用（@Transactional）：活动 disabled=true、updated=now + 多语言 updateForSeckill（原值）+ rel_goods 全部 disabled=true
 * + 删除 promotions_items_tag（promotion_id+company+tag_type=seckill_type，空白回退 normal）；
 * AFTER_COMMIT SeckillActivityEndCommittedEvent → job:138 SalespersonItemsShelvesJob（default 队列 ASYNC REDIS；
 * activityType：normal→seckill，其他→limited_time_sale）。**不删 Redis 秒杀库存**。PUT 触发 @ShopLog。
 * @Activated(routeAlias="Promotions.seckill.statusupdate")。
 */
@Schema(name = "PromotionsSeckillUpdateStatusSuccessEnvelope")
public class PromotionsSeckillUpdateStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSeckillUpdateStatusDataDoc data;

	@Schema(name = "PromotionsSeckillUpdateStatusData")
	public static class PromotionsSeckillUpdateStatusDataDoc {

		@Schema(description = "结束成功，恒 true", example = "true")
		public Boolean status;
	}
}
