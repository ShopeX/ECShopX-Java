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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 购物车数量参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一文案（CartController.getCartItemCount）：参数非法（shop_type 缺失/空白）。
 * 业务失败（嵌入 422）：购物车商品类型不能混合（assertShopTypeSupportedForList：非 distributor/drug/pointsmall）。
 */
@Schema(
		name = "OrdersFrontCartCountParam400Envelope",
		description = "购物车数量参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontCartCountParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartCountParam400DataDoc data;

	@Schema(name = "OrdersFrontCartCountParam400Data")
	public static class OrdersFrontCartCountParam400DataDoc {

		@Schema(description = "错误文案，固定 参数非法", example = "参数非法")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}