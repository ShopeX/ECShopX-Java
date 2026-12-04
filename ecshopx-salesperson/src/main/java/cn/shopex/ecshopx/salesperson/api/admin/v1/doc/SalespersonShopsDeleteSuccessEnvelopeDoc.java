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
 * 仅 OpenAPI 文档；删除门店人员成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * status 恒 true——**salespersonId 非数字直接 true 不删除；查无/0 行也 true**（幂等）。
 * 副作用（@Transactional）：物理 DELETE shop_salesperson + shops_rel_salesperson（id+company）。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="shop.salesperson.del")。
 */
@Schema(name = "SalespersonShopsDeleteSuccessEnvelope")
public class SalespersonShopsDeleteSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonShopsDeleteDataDoc data;

	@Schema(name = "SalespersonShopsDeleteData")
	public static class SalespersonShopsDeleteDataDoc {

		@Schema(description = "恒 true（含 id 非数字/查无场景）", example = "true")
		public Boolean status;
	}
}
