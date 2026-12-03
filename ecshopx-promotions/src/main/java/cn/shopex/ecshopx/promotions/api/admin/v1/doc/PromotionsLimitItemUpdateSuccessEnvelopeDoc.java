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
 * 仅 OpenAPI 文档；更新限购数量成功信封（标准 ApiResult，LimitPromotionLimitItemUpdateService.updateLimitItem）。
 * data = 重查行经 toLimitItemApiMap（itemRowToMap）→ **恒 14 键（id 类字符串化）**，复用 PromotionsLimitCreateItemRow。
 * 副作用：UPDATE promotions_limit_item SET limit_num/updated WHERE company+distributor+item+limit（0 行 → 422「未查询到更新数据」）；
 * 无事务注解、无异步任务。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.limit_item.update")。
 */
@Schema(name = "PromotionsLimitItemUpdateSuccessEnvelope")
public class PromotionsLimitItemUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的限购商品行（恒 14 键；limit_num/updated 为新值）")
	public PromotionsLimitCreateItemRowDoc data;
}