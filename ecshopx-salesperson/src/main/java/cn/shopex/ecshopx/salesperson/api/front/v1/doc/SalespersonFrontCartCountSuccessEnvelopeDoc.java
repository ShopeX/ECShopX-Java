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
 * 仅 OpenAPI 文档；导购购物车数量成功信封（salesperson front
 * SalespersonCartController.getCartItemCount → SalespersonCartCountService.getCartItemCount
 * → SalespersonCartRepository.countCart）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", result)} —— **只有 data，无 code/msg**。
 *
 * <p>data 恒 **2 键**：{@code cart_count} = COUNT(*)（购物车行数），
 * {@code item_count} = SUM(num)（商品件数）。SQL 只按 **company_id + salesperson_id**，
 * **不按 distributor_id、不过滤 is_checked**。
 *
 * <p>聚合值为 NULL（无行时 SUM 为 NULL）→ **0**；数值溢出 int 时截断到 int 边界。
 *
 * <p>副作用：无（只读 SELECT 聚合）。
 */
@Schema(
		name = "SalespersonFrontCartCountSuccessEnvelope",
		description = "导购购物车数量成功信封（**外层只有 data**；data 恒 2 键 cart_count/item_count）")
public class SalespersonFrontCartCountSuccessEnvelopeDoc {

	@Schema(description = "购物车数量统计（恒 2 键）")
	public SalespersonFrontCartCountDataDoc data;

	@Schema(name = "SalespersonFrontCartCountData", description = "购物车数量（2 键）")
	public static class SalespersonFrontCartCountDataDoc {

		@Schema(
				description = "购物车行数（COUNT(*)；按 company_id + salesperson_id，**不过滤选中状态**；无行 → 0）",
				example = "3")
		public Integer cart_count;

		@Schema(
				description = "商品件数（SUM(num)；**NULL → 0**，溢出 int 时截断到 int 边界）",
				example = "7")
		public Integer item_count;
	}
}