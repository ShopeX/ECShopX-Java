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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；校验导购员的店铺信息成功信封（salesperson front
 * ShopSalespersonController.checkDistributorIsValid
 * → ShopSalespersonCheckDistributorIsValidService.checkDistributorIsValid）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", Map.of("status", status))} ——
 * **只有 data，无 code/msg**；data 恒 **1 键 status（布尔）**。
 *
 * <p>**status=false 的四种情形（均不报错）**：
 * <ul>
 *   <li>salesperson_id 或 distributor_id 非 long；</li>
 *   <li>任一为负数（**0 允许通过解析**）；</li>
 *   <li>shops_rel_salesperson 无 (company_id, salesperson_id, shop_id=distributor_id) 关联行；</li>
 *   <li>店铺解析结果为空。</li>
 * </ul>
 *
 * <p>**店铺解析有回落**：distributor_id&gt;0 且该公司下存在有效店铺 → 用之；
 * 否则回落公司默认店（is_default=1），默认店无效或不存在时再回落自营主店（distributor_self=1）；
 * 都没有才为空。因此 **distributor_id=0 或无效值也可能返回 true**。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SalespersonFrontDistributorIsValidSuccessEnvelope",
		description = "校验导购员店铺成功信封（**外层只有 data**；data 恒 1 键 status 布尔）")
public class SalespersonFrontDistributorIsValidSuccessEnvelopeDoc {

	@Schema(description = "校验结果（恒 1 键）")
	public SalespersonFrontDistributorIsValidDataDoc data;

	@Schema(name = "SalespersonFrontDistributorIsValidData")
	public static class SalespersonFrontDistributorIsValidDataDoc {

		@Schema(
				description = "是否有效（存在导购-店铺关联行且店铺可解析 → true；"
						+ "**ID 非数字/负数、无关联行、店铺解析为空 → false，均不报错**）",
				example = "true")
		public Boolean status;
	}
}