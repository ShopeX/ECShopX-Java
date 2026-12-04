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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新门店人员成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用（@Transactional）：UPDATE shop_salesperson（name/mobile 加密、updated=now；0 行 → 422「未查询到更新数据」）
 * + 传值 ID 列表非空时关联全删重建。PUT 触发 @ShopLog。@Activated(routeAlias="shop.salesperson.update")。
 */
@Schema(name = "SalespersonShopsUpdateSuccessEnvelope")
public class SalespersonShopsUpdateSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonShopsUpdateDataDoc data;

	@Schema(name = "SalespersonShopsUpdateData")
	public static class SalespersonShopsUpdateDataDoc {

		@Schema(description = "更新成功，恒 true", example = "true")
		public Boolean status;
	}
}
