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
 * 仅 OpenAPI 文档；扫条形码加入购物车成功信封（salesperson front
 * SalespersonCartController.scanCodeSales → SalespersonScanCodeAddCartService.scanCodeSales）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", result)} —— **只有 data，无外层 code/msg**；
 * 但 **data 内部自带 status 与 msg 两键**（业务提示文案在 data.msg，不是外层 msg）。
 *
 * <p>{@code status} 由加购结果的 cart_id 是否为真决定：
 * 非空且非 0 → true /「加入购物车成功」；否则 false /「加入购物车失败」。
 *
 * <p>**副作用**：复用购物车新增服务（**num=1、is_checked=true、累加**）→
 * INSERT 或 UPDATE companys_saleperson_cart。
 */
@Schema(
		name = "SalespersonFrontScancodeAddcartSuccessEnvelope",
		description = "扫码加购成功信封（**外层只有 data**；data 恒 2 键 status/msg）")
public class SalespersonFrontScancodeAddcartSuccessEnvelopeDoc {

	@Schema(description = "加购结果（恒 2 键）")
	public SalespersonFrontScancodeAddcartDataDoc data;

	@Schema(name = "SalespersonFrontScancodeAddcartData", description = "加购结果（2 键）")
	public static class SalespersonFrontScancodeAddcartDataDoc {

		@Schema(description = "是否加购成功（cart_id 非空且非 0 → true）", example = "true")
		public Boolean status;

		@Schema(
				description = "业务提示文案（**在 data 内，不是外层 msg**）",
				example = "加入购物车成功",
				allowableValues = {"加入购物车成功", "加入购物车失败"})
		public String msg;
	}
}