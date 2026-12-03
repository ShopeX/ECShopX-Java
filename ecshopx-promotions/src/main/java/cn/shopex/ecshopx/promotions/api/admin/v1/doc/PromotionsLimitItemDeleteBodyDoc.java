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
 * 仅 OpenAPI 文档；删除限购商品请求体（DELETE /limit_items/{limitId}，@FlexibleBody(required=false) Map；
 * query 同名键等价合并，body 覆盖 query）。证据 LimitPromotionsController.deleteLimitItem + parseDeleteLimitItemPositiveId。
 * **path limitId 不参与删除**（服务仅按 company_id+distributor_id+item_id 删）；company_id 由 JWT 覆盖。
 * item_id/distributor_id 均必填正整数（缺失/空白/＜1/非数字 → 各自 422）。
 */
@Schema(name = "PromotionsLimitItemDeleteBody")
public class PromotionsLimitItemDeleteBodyDoc {

	@Schema(description = "商品 item ID（**必填正整数**；缺失/空白/＜1/非数字 → 422「商品ID错误」）",
			example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object item_id;

	@Schema(description = "店铺 distributor ID（**必填正整数**；缺失/空白/＜1/非数字 → 422「店铺ID错误」；平台行传实际 distributor_id）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object distributor_id;
}