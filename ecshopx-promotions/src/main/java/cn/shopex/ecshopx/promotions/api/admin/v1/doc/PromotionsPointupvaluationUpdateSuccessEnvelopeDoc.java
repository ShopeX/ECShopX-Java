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
 * 仅 OpenAPI 文档；修改积分升值成功信封（标准 ApiResult，PointupvaluationActivityCreateService.updateActivity）。
 * data=重查行恒 13 键（toApiRow，同创建返回，复用 PromotionsPointupvaluationCreateRow；DB 原值不多语言覆盖）。
 * 副作用（@Transactional）：UPDATE point_upvaluation 全量业务列 + updated=now（0 行 → 422）+ 回读（null → 422「活动创建后读取失败」）+
 * 多语言 title UPSERT；无异步任务。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.pointupvaluation.update")。
 */
@Schema(name = "PromotionsPointupvaluationUpdateSuccessEnvelope")
public class PromotionsPointupvaluationUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后活动行（恒 13 键）")
	public PromotionsPointupvaluationCreateRowDoc data;
}