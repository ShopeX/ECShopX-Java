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
 * 仅 OpenAPI 文档；创建满减满折成功信封（**标准 ApiResult**，MarketingActivityController.createMarketingActivity:123）。
 * data = 活动行（41 键基础 + 条件 last_seconds，上限 42，见 PromotionsMarketingCreateRow）。
 * 副作用（createInTransaction @Transactional）：INSERT promotions_marketing_activity + 分类关联（use_bound=2）
 * + 活动商品关联/赠品关联（先删后插）+ 多语言 title/description upsert + 促销标签 Job 入队；
 * **afterCommit**：导购上架 Job + MarketingActivityCommittedEvent 事件；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="marketing.add")。
 */
@Schema(name = "PromotionsMarketingCreateSuccessEnvelope")
public class PromotionsMarketingCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建活动行（41 键基础，上限 42）")
	public PromotionsMarketingCreateRowDoc data;
}
