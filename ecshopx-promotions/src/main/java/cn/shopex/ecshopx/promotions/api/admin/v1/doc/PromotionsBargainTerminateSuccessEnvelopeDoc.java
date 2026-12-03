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
 * 仅 OpenAPI 文档；终止助力成功信封（标准 ApiResult，BargainPromotionsController.terminateBargain）。
 * data = 终止后回读行（恒 23 键，复用 PromotionsBargainDetailRow；end_time=now、updated=now、is_expired 判定的边界随实现）。
 * **已过期（end_time≤now）→ 不写库直接回读返回（幂等成功）**。
 * 副作用（@Transactional）：end_time>now 时 UPDATE end_time/updated=now → 回读（0 行/查无 → 422）；
 * **无 company 归属校验（selectById 不带 company 条件）**；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="Promotions.bargains.terminate")。
 */
@Schema(name = "PromotionsBargainTerminateSuccessEnvelope")
public class PromotionsBargainTerminateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "终止后助力行（恒 23 键）")
	public PromotionsBargainDetailRowDoc data;
}
