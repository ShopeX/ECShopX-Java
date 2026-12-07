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
 * 仅 OpenAPI 文档；导购购物车新增成功信封（salesperson front
 * SalespersonCartController.cartdataAdd → SalespersonCartAddDataService.addCartdata
 * → SalespersonCartRepository.create / updateOneBy）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", result)} —— **只有 data，无 code/msg**。
 *
 * <p>**data 两种形态**：
 * <ul>
 *   <li>新增或更新 → **9 键购物车行**；</li>
 *   <li>**num ≤0 且已有该行 → 删除该行并返回空对象 {}**（删除语义，不是错误）。</li>
 * </ul>
 *
 * <p>**副作用（GET 但有写）**：INSERT / UPDATE / DELETE companys_saleperson_cart。
 * 更新时 {@code is_accumulate=true}（缺省）为**累加**已有 num，false 为**覆盖**。
 */
@Schema(
		name = "SalespersonFrontCartAddSuccessEnvelope",
		description = "导购购物车新增成功信封（**外层只有 data**；新增/更新 9 键，删除时 data 为 {}）")
public class SalespersonFrontCartAddSuccessEnvelopeDoc {

	@Schema(description = "购物车行（9 键）；**num≤0 且已存在时为删除，data 为空对象 {}**")
	public SalespersonFrontCartAddDataDoc data;

	@Schema(name = "SalespersonFrontCartAddData", description = "购物车行（9 键；删除分支为空对象）")
	public static class SalespersonFrontCartAddDataDoc {

		@Schema(description = "购物车行 ID", example = "8001")
		public Long cart_id;

		@Schema(description = "导购员 ID（取自鉴权结果）", example = "301")
		public Long salesperson_id;

		@Schema(description = "商品 SKU ID", example = "1001")
		public Long item_id;

		@Schema(
				description = "组合商品明细（**本端点不读该入参**，新增时恒空串）",
				example = "")
		public String package_items;

		@Schema(description = "数量（更新时按 is_accumulate 累加或覆盖）", example = "2")
		public Long num;

		@Schema(description = "公司 ID（取自鉴权结果）", example = "38")
		public Long company_id;

		@Schema(description = "是否选中（入参 is_checked 缺省 true）", example = "true")
		public Boolean is_checked;

		@Schema(description = "店铺 ID（取自鉴权结果的 distributor_id）", example = "12")
		public Long distributor_id;

		@Schema(
				description = "特殊类型（**由服务端按商品行判定**，空 → normal；入参不可指定）",
				example = "normal")
		public String special_type;
	}
}