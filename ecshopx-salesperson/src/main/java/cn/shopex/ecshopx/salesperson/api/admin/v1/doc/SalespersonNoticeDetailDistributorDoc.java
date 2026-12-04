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
 * 仅 OpenAPI 文档；distributors 数组元素（恒 1 键 name；店铺查无 → null；按 distributor_id JSON 数组顺序）。
 */
@Schema(name = "SalespersonNoticeDetailDistributor")
public class SalespersonNoticeDetailDistributorDoc {

	@Schema(description = "店铺名（查无 → null）", example = "示例门店")
	public String name;
}
