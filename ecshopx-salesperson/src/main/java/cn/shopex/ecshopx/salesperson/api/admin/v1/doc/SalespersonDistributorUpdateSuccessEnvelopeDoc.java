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
 * 仅 OpenAPI 文档；更新店铺导购员成功信封（**非 ApiResult：控制器直接返回 {"data":payload}，无 code/msg 键**）。
 * data 恒 2 键：status=true + **mobileFindData 恒空对象 {}**（实现注释明确不返回实体）。
 * 副作用（TransactionTemplate）：UPDATE shop_salesperson（updated=now + 传值列；0 行 → 422「未查询到更新数据」）
 * + distributor_id 非空时全删重建 shops_rel_salesperson（store_type=distributor）。PUT 触发 @ShopLog。
 * @Activated(routeAlias="distribution.salesman.update")。
 */
@Schema(name = "SalespersonDistributorUpdateSuccessEnvelope")
public class SalespersonDistributorUpdateSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 2 键）")
	public SalespersonDistributorUpdateDataDoc data;

	@Schema(name = "SalespersonDistributorUpdateData")
	public static class SalespersonDistributorUpdateDataDoc {

		@Schema(description = "更新成功，恒 true", example = "true")
		public Boolean status;

		@Schema(description = "**恒空对象 {}**（不返回实体）")
		public Object mobileFindData;
	}
}
