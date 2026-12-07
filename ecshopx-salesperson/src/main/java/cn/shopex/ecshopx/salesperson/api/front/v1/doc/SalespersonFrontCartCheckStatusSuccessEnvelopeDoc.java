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
 * 仅 OpenAPI 文档；修改购物车选中状态成功信封（salesperson front
 * SalespersonCartController.updateCartCheckStatus）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", Map.of("status", true))} ——
 * **只有 data，无 code/msg**；data 恒 **1 键 status=true（布尔）**。
 *
 * <p>**status 恒 true，与实际影响行数无关**：UPDATE 未命中任何行同样返回 true。
 *
 * <p>**副作用**：UPDATE companys_saleperson_cart 的 is_checked，
 * 条件为 **company_id + cart_id（单个用 =，多个用 IN）**，**不校验 salesperson_id 归属**。
 */
@Schema(
		name = "SalespersonFrontCartCheckStatusSuccessEnvelope",
		description = "修改购物车选中状态成功信封（**外层只有 data**；data 恒 status=true）")
public class SalespersonFrontCartCheckStatusSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonFrontCartCheckStatusDataDoc data;

	@Schema(name = "SalespersonFrontCartCheckStatusData")
	public static class SalespersonFrontCartCheckStatusDataDoc {

		@Schema(description = "恒布尔 true（**未命中任何行也返回 true**）", example = "true")
		public Boolean status;
	}
}