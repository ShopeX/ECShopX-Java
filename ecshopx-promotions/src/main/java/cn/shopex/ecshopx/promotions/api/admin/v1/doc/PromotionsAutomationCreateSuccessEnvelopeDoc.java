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
 * 仅 OpenAPI 文档；创建自动化营销成功信封（标准 ApiResult，ActivityPromotionsController.createActivity）。
 * data = 新建活动行（恒 15 键，见 PromotionsAutomationCreateRow）。
 * 副作用：INSERT promotions_promotion_activity（status=valid，created/updated=now）+ 多语言 title upsert + 回读；
 * 回读失败 → 422「活动创建后读取失败」；**无 @Transactional**；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="promotions.activity.create")。
 */
@Schema(name = "PromotionsAutomationCreateSuccessEnvelope")
public class PromotionsAutomationCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建活动行（恒 15 键）")
	public PromotionsAutomationCreateRowDoc data;
}
