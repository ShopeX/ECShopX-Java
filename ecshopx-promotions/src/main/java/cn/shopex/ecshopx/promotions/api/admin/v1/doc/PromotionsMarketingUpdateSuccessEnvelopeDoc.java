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
 * 仅 OpenAPI 文档；修改满减满折成功信封（标准 ApiResult，MarketingActivityController.updateMarketingActivity）。
 * data = 更新后活动行（与创建同构 entityToResponseMap，41 键基础 + 条件 last_seconds，上限 42，复用 PromotionsMarketingCreateRow；
 * created/release_time 保留原值，updated=now）。
 * 副作用（updateInTransaction @Transactional）：删旧分类关联 → updateById 活动（0 行 → 422「未查询到更新数据」）
 * → 重建分类/商品/赠品关联（先删后插）→ 多语言 upsert → 促销标签 Job；afterCommit 导购上架 Job + 活动事件；
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="marketing.update")。
 */
@Schema(name = "PromotionsMarketingUpdateSuccessEnvelope")
public class PromotionsMarketingUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后活动行（41 键基础，上限 42）")
	public PromotionsMarketingCreateRowDoc data;
}
