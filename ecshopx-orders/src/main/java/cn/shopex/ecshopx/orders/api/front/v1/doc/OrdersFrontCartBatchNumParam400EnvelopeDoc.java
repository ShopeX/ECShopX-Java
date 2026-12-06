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
 * 仅 OpenAPI 文档；H5 批量改数量参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案：参数非法（cart 缺失/null/非 List/元素非对象；item_id 非数字串或非简单类型）；
 * 购物车id必填（cart_id 缺失/null/空白/非数字串）；购物车商品数量必填（num 缺失/null/空白串）。
 */
@Schema(
		name = "OrdersFrontCartBatchNumParam400Envelope",
		description = "批量改数量参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontCartBatchNumParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartBatchNumParam400DataDoc data;

	@Schema(name = "OrdersFrontCartBatchNumParam400Data")
	public static class OrdersFrontCartBatchNumParam400DataDoc {

		@Schema(description = "错误文案（参数非法 / 购物车id必填 / 购物车商品数量必填）", example = "购物车id必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}