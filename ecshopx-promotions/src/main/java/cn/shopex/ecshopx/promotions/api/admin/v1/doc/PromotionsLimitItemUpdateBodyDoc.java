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
 * 仅 OpenAPI 文档；更新限购数量请求体（PUT /limit_items/{limitId}，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 LimitPromotionsController.updateLimitItem + LimitPromotionLimitItemUpdateService。
 * company_id 由 JWT 覆盖；limit_id 由控制器以 path 解析值覆盖（正整数，否则 422「未查询到更新数据」）。
 * 三键均先「非空」校验（各自文案）再「≥1 整数」校验（各自文案）；**limit_num 无上限**（与导入 1-9999 不同）。
 */
@Schema(name = "PromotionsLimitItemUpdateBody")
public class PromotionsLimitItemUpdateBodyDoc {

	@Schema(description = "限购数量（**必填**；缺失/空白 → 422「限购数量不能为空」；＜1/非整数 → 422「限购数量格式错误」；**无上限**）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object limit_num;

	@Schema(description = "商品 item ID（**必填**；缺失/空白 → 422「商品ID不能为空」；＜1/非整数 → 422「商品ID必须为大于等于1的整数」）",
			example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object item_id;

	@Schema(description = "店铺 distributor ID（**必填**；缺失/空白 → 422「店铺ID不能为空」；＜1/非整数 → 422「店铺ID必须为大于等于1的整数」）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object distributor_id;
}