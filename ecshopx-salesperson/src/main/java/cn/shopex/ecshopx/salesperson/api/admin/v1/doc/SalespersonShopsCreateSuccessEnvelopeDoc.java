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
 * 仅 OpenAPI 文档；添加门店人员成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用（@Transactional）：INSERT shop_salesperson（name/mobile 加密；shop_id=首个门店 ID 或 0；created_time=now）
 * + 按 shopIds/distributorIds 逐条 INSERT shops_rel_salesperson（store_type=shop/distributor）。POST 触发 @ShopLog。
 * @Activated(routeAlias="shop.salesperson.create")。
 */
@Schema(name = "SalespersonShopsCreateSuccessEnvelope")
public class SalespersonShopsCreateSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonShopsCreateDataDoc data;

	@Schema(name = "SalespersonShopsCreateData")
	public static class SalespersonShopsCreateDataDoc {

		@Schema(description = "添加成功，恒 true", example = "true")
		public Boolean status;
	}
}
