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
 * 仅 OpenAPI 文档；取消限购成功信封（标准 ApiResult，LimitPromotionCancelService.cancel）。
 * data 恒 18 键（buildLimitPromotionCancelWireMap，**无 items**），见 PromotionsLimitCancelRow。
 * **不校验活动状态（未开始/进行中/已结束均可取消，可重复）**。
 * 副作用（@Transactional）：UPDATE promotions_limit end_time=now-1/updated=now + UPDATE 全部 promotions_limit_item 行 end_time=now-1/updated=now；
 * 不删行、不清计数、无异步任务。DELETE 触发 @ShopLog。@Activated(routeAlias="promotions.limit.cancel")。
 */
@Schema(name = "PromotionsLimitCancelSuccessEnvelope")
public class PromotionsLimitCancelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消后活动行（恒 18 键；end_time=now-1）")
	public PromotionsLimitCancelRowDoc data;
}