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
 * 仅 OpenAPI 文档；修改秒杀成功信封（标准 ApiResult，updateSeckillActivity → enrichUpdateResponse=assembleAdminSeckillReadPayload）。
 * data=重查行经详情覆写（distributor_id 数组/otherext 对象/status/last_seconds/5 *_date）+ items 21 键重建行，恒 32-33 键；
 * **is_activity_rebate/is_free_shipping 保持 Boolean（与详情字符串不同）**。行复用 PromotionsSeckillListRow 形态但含 items——见字段说明。
 * 副作用（@Transactional）：UPDATE 活动 + 多语言 UPDATE + rel_goods 全删重建 + normal hset Redis 库存（TTL=end+1 天）+ job:143（slow）；
 * AFTER_COMMIT job:138 + CommittedEvent。PUT 触发 @ShopLog。@Activated(routeAlias="Promotions.seckill.update")。
 */
@Schema(name = "PromotionsSeckillUpdateSuccessEnvelope")
public class PromotionsSeckillUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后活动行（创建 26 键 + status/last_seconds 条件/5 *_date 覆写；distributor_id 数组、otherext 对象；items 21 键重建行）")
	public PromotionsSeckillUpdateRowDoc data;
}